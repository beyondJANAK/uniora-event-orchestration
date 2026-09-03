package com.uniora.ems.chat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Every frame on the chat WebSocket, both directions, is one of these. Voice (Phase 2) reuses
// this same one-socket-per-user-per-event connection rather than opening a second channel -
// CALL_JOIN/CALL_LEAVE/PTT_START/PTT_END/CALL_SIGNAL are the client<->server voice messages,
// PRESENCE is server->client only (who's currently in the voice channel).
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WsEnvelope {
    private WsMessageType type;
    private Object payload;

    public enum WsMessageType {
        CHAT_MESSAGE, SYSTEM, ERROR,
        CALL_JOIN, CALL_LEAVE, CALL_SIGNAL, PTT_START, PTT_END, PRESENCE,
        // Client -> server: edit/delete one of the sender's own messages, toggle an emoji reaction.
        MESSAGE_EDIT, MESSAGE_DELETE, REACTION_TOGGLE,
        // Server -> client: broadcasts reflecting the above, plus the group "seen up to" watermark
        // (see EventChatService#markRead / ChatSeenRes).
        MESSAGE_EDITED, MESSAGE_DELETED, REACTION_UPDATED, SEEN_UPDATE
    }
}
