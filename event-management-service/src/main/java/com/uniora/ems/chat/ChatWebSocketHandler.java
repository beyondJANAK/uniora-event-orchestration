package com.uniora.ems.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uniora.ems.enums.ChatSenderType;
import com.uniora.ems.service.EventChatService;
import com.uniora.shared_library.exception.AppException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;

/**
 * One session per connected user per event room. Identity was already resolved at handshake
 * time (see ChatHandshakeInterceptor) and is read back from session attributes here - there is
 * no request-scoped AuthenticatedUser/AuthenticatedStaff bean available in this class.
 *
 * Multiplexes both text chat (CHAT_MESSAGE) and voice-channel signaling (CALL_JOIN/CALL_LEAVE/
 * PTT_START/PTT_END/CALL_SIGNAL) over this one connection - see WsEnvelope for the frame format.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final EventChatService eventChatService;
    private final ChatSessionRegistry chatSessionRegistry;
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long eventId = eventIdOf(session);
        ChatParticipant participant = participantOf(session);
        chatSessionRegistry.register(eventId, session, participant);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long eventId = eventIdOf(session);
        ChatParticipant participant = participantOf(session);
        try {
            WsEnvelope envelope = objectMapper.readValue(message.getPayload(), WsEnvelope.class);
            switch (envelope.getType()) {
                case CHAT_MESSAGE -> {
                    String content = extractString(envelope.getPayload(), "content");
                    Long replyToId = extractLong(envelope.getPayload(), "replyToId");
                    Long attachmentId = extractLong(envelope.getPayload(), "attachmentId");
                    String attachmentName = extractString(envelope.getPayload(), "attachmentName");
                    String attachmentType = extractString(envelope.getPayload(), "attachmentType");
                    Long attachmentSize = extractLong(envelope.getPayload(), "attachmentSize");
                    eventChatService.sendMessage(eventId, participant, content, replyToId,
                            attachmentId, attachmentName, attachmentType, attachmentSize);
                }
                case MESSAGE_EDIT -> {
                    Long messageId = extractLong(envelope.getPayload(), "messageId");
                    String content = extractString(envelope.getPayload(), "content");
                    eventChatService.editMessage(eventId, participant, messageId, content);
                }
                case MESSAGE_DELETE -> {
                    Long messageId = extractLong(envelope.getPayload(), "messageId");
                    eventChatService.deleteMessage(eventId, participant, messageId);
                }
                case REACTION_TOGGLE -> {
                    Long messageId = extractLong(envelope.getPayload(), "messageId");
                    String emoji = extractString(envelope.getPayload(), "emoji");
                    eventChatService.toggleReaction(eventId, participant, messageId, emoji);
                }
                case CALL_JOIN -> chatSessionRegistry.joinCall(eventId, participant, session.getId());
                case CALL_LEAVE -> chatSessionRegistry.leaveCall(eventId, participant, session.getId());
                case PTT_START -> {
                    if (!chatSessionRegistry.tryAcquireSpeaker(eventId, participant)) {
                        sendError(eventId, session, "Someone else is already speaking");
                    }
                }
                case PTT_END -> chatSessionRegistry.releaseSpeakerIfHolder(eventId, participant);
                case CALL_SIGNAL -> handleCallSignal(eventId, participant, envelope.getPayload());
                default -> { /* SYSTEM/ERROR/PRESENCE are server->client only */ }
            }
        } catch (AppException e) {
            sendError(eventId, session, e.getMessage());
        } catch (Exception e) {
            log.warn("Failed to handle chat WS message on session {}: {}", session.getId(), e.getMessage());
            sendError(eventId, session, "Could not process message");
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long eventId = eventIdOf(session);
        ChatParticipant participant = participantOf(session);
        chatSessionRegistry.unregister(session);
        // Also drop this session from the voice channel and (if it was their last one) release
        // the PTT floor, in case the client crashed/lost connection instead of sending
        // CALL_LEAVE/PTT_END first. leaveCall is keyed by session id and a no-op if this session
        // was never in the call, so it's safe to always call - including when the participant has
        // another tab still open for chat only, which previously suppressed this cleanup entirely.
        if (eventId != null && participant != null) {
            chatSessionRegistry.leaveCall(eventId, participant, session.getId());
        }
    }

    @SuppressWarnings("unchecked")
    private void handleCallSignal(Long eventId, ChatParticipant from, Object payload) {
        if (!(payload instanceof Map<?, ?> map)) {
            return;
        }
        Map<String, Object> data = (Map<String, Object>) map;
        ChatSenderType targetType = ChatSenderType.valueOf(String.valueOf(data.get("targetType")));
        Long targetRefId = ((Number) data.get("targetRefId")).longValue();
        String kind = String.valueOf(data.get("kind"));
        Object sdpOrIce = data.get("data");

        Map<String, Object> outgoing = Map.of(
                "fromType", from.getType(),
                "fromRefId", from.getRefId(),
                "fromName", from.getName(),
                "kind", kind,
                "data", sdpOrIce
        );
        chatSessionRegistry.sendToParticipant(eventId, targetType, targetRefId,
                new WsEnvelope(WsEnvelope.WsMessageType.CALL_SIGNAL, outgoing));
    }

    @SuppressWarnings("unchecked")
    private String extractString(Object payload, String key) {
        if (payload instanceof Map<?, ?> map) {
            Object value = ((Map<String, Object>) map).get(key);
            return value == null ? null : value.toString();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private Long extractLong(Object payload, String key) {
        if (payload instanceof Map<?, ?> map) {
            Object value = ((Map<String, Object>) map).get(key);
            if (value instanceof Number n) {
                return n.longValue();
            }
        }
        return null;
    }

    private void sendError(Long eventId, WebSocketSession session, String message) {
        if (eventId == null) {
            return;
        }
        chatSessionRegistry.sendToSession(eventId, session.getId(), new WsEnvelope(WsEnvelope.WsMessageType.ERROR, message));
    }

    private Long eventIdOf(WebSocketSession session) {
        return (Long) session.getAttributes().get(ChatHandshakeInterceptor.ATTR_EVENT_ID);
    }

    private ChatParticipant participantOf(WebSocketSession session) {
        return (ChatParticipant) session.getAttributes().get(ChatHandshakeInterceptor.ATTR_PARTICIPANT);
    }
}
