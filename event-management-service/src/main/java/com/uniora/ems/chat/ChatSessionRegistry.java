package com.uniora.ems.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uniora.ems.enums.ChatSenderType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

import java.io.IOException;
import java.time.Duration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory registry of live chat sessions AND the voice-channel state (who's in the call,
 * who currently holds the push-to-talk lock) for each event room. Single-instance design: works
 * as-is with one event-management-service replica (the norm for this project today). If this
 * service is ever scaled to multiple replicas, broadcast()/sendToParticipant() would need a
 * RabbitMQ topic-exchange relay so a message sent to a session on instance A also reaches
 * members connected to instance B - not built now because there's nothing to scale yet, per
 * YAGNI. The PTT lock is kept in-memory (not Redis) for the same reason - it's only meaningful
 * relative to sessions already tracked in-memory on this instance.
 *
 * Concurrency model: every mutation of an event's voice-channel state (join/leave/speaker lock)
 * happens inside a per-event monitor (see lockFor()) - not one lock shared by every event in the
 * service, and not left to ConcurrentHashMap's per-element atomicity alone. That matters because
 * a join/leave also has to decide the outgoing PRESENCE snapshot and broadcast it, and the
 * decide+broadcast pair needs to be atomic relative to any other join/leave/PTT change on the
 * SAME event, or two concurrent changes can broadcast their PRESENCE snapshots out of order
 * (client sees [A,B] then a stale [A]). Per-event locking gives that ordering guarantee without
 * serializing unrelated events against each other. Holding the lock across the broadcast's
 * network I/O is a deliberate trade-off: event rooms here are small (an organizer + their staff),
 * and ConcurrentWebSocketSessionDecorator bounds how long a single slow session can stall it.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatSessionRegistry {

    // Soft lock: if the holder's client crashes without sending PTT_END, this is the longest
    // anyone else is blocked from talking before the lock self-expires.
    private static final Duration PTT_LOCK_TTL = Duration.ofSeconds(15);

    // Bounds how long broadcast()/sendToParticipant() can be stuck on one slow/stalled client
    // before ConcurrentWebSocketSessionDecorator gives up and force-closes that session -
    // without this, one bad connection could block a synchronized per-event section indefinitely.
    private static final int SEND_TIME_LIMIT_MS = 8_000;
    private static final int SEND_BUFFER_SIZE_LIMIT = 512 * 1024;

    private final ObjectMapper objectMapper;

    // Keyed by session id (not the WebSocketSession itself as a Set element) because the value
    // stored here is a ConcurrentWebSocketSessionDecorator wrapping the session Spring hands to
    // afterConnectionEstablished - callers elsewhere (unregister, handleTextMessage) only ever
    // have the raw, undecorated session, and looking it up/removing it by id sidesteps any
    // identity/equals mismatch between the raw and decorated instances.
    private final Map<Long, Map<String, WebSocketSession>> sessionsByEvent = new ConcurrentHashMap<>();
    private final Map<String, ChatParticipant> participantBySessionId = new ConcurrentHashMap<>();
    private final Map<String, Long> eventBySessionId = new ConcurrentHashMap<>();

    // One monitor per event that has ever had voice-channel activity - never removed (bounded by
    // the number of distinct events, acceptable for this single-instance in-memory design).
    private final Map<Long, Object> eventLocks = new ConcurrentHashMap<>();

    // participant -> the set of this participant's session ids currently in the call. A plain
    // HashMap/HashSet is fine (not a concurrent collection) because every access to an event's
    // entry happens inside that event's monitor - see lockFor(). Tracking by session id (not just
    // participant identity) is what makes multi-tab/multi-device correct: the same person joined
    // from two tabs only actually leaves the call roster once neither tab is in it any more.
    private final Map<Long, Map<ChatParticipant, Set<String>>> callSessionsByEvent = new ConcurrentHashMap<>();
    private final Map<Long, SpeakerLock> speakerByEvent = new ConcurrentHashMap<>();

    private record SpeakerLock(ChatParticipant holder, long expiresAtMillis) {}

    private Object lockFor(Long eventId) {
        return eventLocks.computeIfAbsent(eventId, k -> new Object());
    }

    public void register(Long eventId, WebSocketSession session, ChatParticipant participant) {
        WebSocketSession safeSession = new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, SEND_BUFFER_SIZE_LIMIT);
        sessionsByEvent.computeIfAbsent(eventId, k -> new ConcurrentHashMap<>()).put(session.getId(), safeSession);
        participantBySessionId.put(session.getId(), participant);
        eventBySessionId.put(session.getId(), eventId);
    }

    public void unregister(WebSocketSession session) {
        Long eventId = eventBySessionId.remove(session.getId());
        participantBySessionId.remove(session.getId());
        if (eventId != null) {
            Map<String, WebSocketSession> sessions = sessionsByEvent.get(eventId);
            if (sessions != null) {
                sessions.remove(session.getId());
                if (sessions.isEmpty()) {
                    sessionsByEvent.remove(eventId);
                }
            }
        }
    }

    public ChatParticipant participantOf(WebSocketSession session) {
        return participantBySessionId.get(session.getId());
    }

    public boolean isConnected(Long eventId, ChatSenderType type, Long refId) {
        Map<String, WebSocketSession> sessions = sessionsByEvent.get(eventId);
        if (sessions == null) {
            return false;
        }
        return sessions.keySet().stream().anyMatch(sessionId -> {
            ChatParticipant p = participantBySessionId.get(sessionId);
            return p != null && p.getType() == type && p.getRefId().equals(refId);
        });
    }

    // ── Voice channel presence ──

    // sessionId identifies which of this participant's (possibly several, multi-tab) connections
    // is joining - see the class javadoc on why membership is tracked per-session, not just per
    // participant. Mutates and broadcasts the resulting roster atomically under this event's lock.
    public void joinCall(Long eventId, ChatParticipant participant, String sessionId) {
        List<ChatParticipant> snapshot;
        synchronized (lockFor(eventId)) {
            Map<ChatParticipant, Set<String>> sessions = callSessionsByEvent.computeIfAbsent(eventId, k -> new LinkedHashMap<>());
            sessions.computeIfAbsent(participant, k -> new HashSet<>()).add(sessionId);
            snapshot = List.copyOf(sessions.keySet());
        }
        broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.PRESENCE, snapshot));
    }

    // Only actually removes the participant from the call roster once none of their sessions are
    // left in it - so closing one of two tabs that both joined the call doesn't wrongly evict them
    // while the other tab is still there. When they do fully leave, also releases the PTT floor if
    // they held it (a participant who's left obviously isn't still speaking).
    public void leaveCall(Long eventId, ChatParticipant participant, String sessionId) {
        List<ChatParticipant> snapshot;
        boolean stillInCall;
        synchronized (lockFor(eventId)) {
            Map<ChatParticipant, Set<String>> sessions = callSessionsByEvent.get(eventId);
            if (sessions == null) {
                stillInCall = false;
                snapshot = List.of();
            } else {
                Set<String> sids = sessions.get(participant);
                stillInCall = false;
                if (sids != null) {
                    sids.remove(sessionId);
                    if (!sids.isEmpty()) {
                        stillInCall = true;
                    } else {
                        sessions.remove(participant);
                    }
                }
                if (sessions.isEmpty()) {
                    callSessionsByEvent.remove(eventId);
                }
                snapshot = List.copyOf(sessions.keySet());
            }
        }
        broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.PRESENCE, snapshot));
        if (!stillInCall) {
            releaseSpeakerIfHolder(eventId, participant);
        }
    }

    public List<ChatParticipant> currentCallParticipants(Long eventId) {
        synchronized (lockFor(eventId)) {
            Map<ChatParticipant, Set<String>> sessions = callSessionsByEvent.get(eventId);
            return sessions == null ? List.of() : List.copyOf(sessions.keySet());
        }
    }

    // ── Push-to-talk lock (soft - see PTT_LOCK_TTL) ──

    // Returns true if the caller now holds the floor (either freshly acquired, or already held
    // it - re-pressing Talk while already speaking is a no-op success, not a conflict). Broadcasts
    // PTT_START under the same per-event lock as the acquire so a losing caller never sees a
    // stale "I'm the speaker" state before the winner's broadcast lands.
    public boolean tryAcquireSpeaker(Long eventId, ChatParticipant participant) {
        synchronized (lockFor(eventId)) {
            SpeakerLock current = speakerByEvent.get(eventId);
            long now = System.currentTimeMillis();
            if (current != null && current.expiresAtMillis() > now && !current.holder().equals(participant)) {
                return false;
            }
            speakerByEvent.put(eventId, new SpeakerLock(participant, now + PTT_LOCK_TTL.toMillis()));
        }
        broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.PTT_START, participant));
        return true;
    }

    // No-op if this participant doesn't currently hold the lock (already released, expired, or
    // never held it) - avoids one client's stale PTT_END clearing someone else's active turn.
    // Still broadcasts PTT_END unconditionally (matches the original semantics): clients treat it
    // as "this participant stopped talking," which is true whether or not the server-side lock
    // needed clearing.
    public void releaseSpeakerIfHolder(Long eventId, ChatParticipant participant) {
        synchronized (lockFor(eventId)) {
            SpeakerLock current = speakerByEvent.get(eventId);
            if (current != null && current.holder().equals(participant)) {
                speakerByEvent.remove(eventId);
            }
        }
        broadcast(eventId, new WsEnvelope(WsEnvelope.WsMessageType.PTT_END, participant));
    }

    public Optional<ChatParticipant> currentSpeaker(Long eventId) {
        synchronized (lockFor(eventId)) {
            SpeakerLock current = speakerByEvent.get(eventId);
            if (current == null || current.expiresAtMillis() <= System.currentTimeMillis()) {
                return Optional.empty();
            }
            return Optional.of(current.holder());
        }
    }

    // Sends directly to one session by id, going through the same decorated WebSocketSession
    // broadcast()/sendToParticipant() use (see register()) rather than the raw session handler
    // callbacks receive - keeps error frames from racing a concurrent broadcast on the same
    // underlying connection.
    public void sendToSession(Long eventId, String sessionId, WsEnvelope envelope) {
        Map<String, WebSocketSession> sessions = sessionsByEvent.get(eventId);
        if (sessions == null) {
            return;
        }
        WebSocketSession session = sessions.get(sessionId);
        if (session == null) {
            return;
        }
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(envelope)));
            }
        } catch (Exception e) {
            log.warn("Failed to deliver message to session {}: {}", sessionId, e.getMessage());
        }
    }

    // ── Targeted delivery (WebRTC signaling - only the specific peer, not the whole room) ──

    public void sendToParticipant(Long eventId, ChatSenderType type, Long refId, WsEnvelope envelope) {
        Map<String, WebSocketSession> sessions = sessionsByEvent.get(eventId);
        if (sessions == null) {
            return;
        }
        String json;
        try {
            json = objectMapper.writeValueAsString(envelope);
        } catch (Exception e) {
            log.error("Failed to serialize signal for event {}: {}", eventId, e.getMessage());
            return;
        }
        TextMessage message = new TextMessage(json);
        for (Map.Entry<String, WebSocketSession> entry : sessions.entrySet()) {
            ChatParticipant p = participantBySessionId.get(entry.getKey());
            if (p != null && p.getType() == type && p.getRefId().equals(refId)) {
                WebSocketSession session = entry.getValue();
                try {
                    if (session.isOpen()) {
                        session.sendMessage(message);
                    }
                } catch (IOException e) {
                    log.warn("Failed to deliver signal to session {}: {}", entry.getKey(), e.getMessage());
                }
            }
        }
    }

    public void broadcast(Long eventId, WsEnvelope envelope) {
        Map<String, WebSocketSession> sessions = sessionsByEvent.get(eventId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        String json;
        try {
            json = objectMapper.writeValueAsString(envelope);
        } catch (Exception e) {
            log.error("Failed to serialize chat envelope for event {}: {}", eventId, e.getMessage());
            return;
        }
        TextMessage message = new TextMessage(json);
        for (Map.Entry<String, WebSocketSession> entry : sessions.entrySet()) {
            WebSocketSession session = entry.getValue();
            try {
                if (session.isOpen()) {
                    session.sendMessage(message);
                }
            } catch (IOException e) {
                log.warn("Failed to deliver chat message to session {}: {}", entry.getKey(), e.getMessage());
            }
        }
    }

    // Used when a staff member's assignment is removed while they're connected - they lose
    // access to the room immediately rather than at their next reconnect attempt.
    public void disconnectParticipant(Long eventId, ChatSenderType type, Long refId, String reason) {
        Map<String, WebSocketSession> sessions = sessionsByEvent.get(eventId);
        if (sessions == null) {
            return;
        }
        for (Map.Entry<String, WebSocketSession> entry : Map.copyOf(sessions).entrySet()) {
            ChatParticipant p = participantBySessionId.get(entry.getKey());
            if (p != null && p.getType() == type && p.getRefId().equals(refId)) {
                try {
                    entry.getValue().close(CloseStatus.POLICY_VIOLATION.withReason(reason));
                } catch (IOException e) {
                    log.warn("Failed to force-close session {}: {}", entry.getKey(), e.getMessage());
                }
            }
        }
    }
}
