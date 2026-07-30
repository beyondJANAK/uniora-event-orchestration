package com.uniora.ems.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.uniora.ems.enums.ChatSenderType;
import lombok.Getter;

import java.util.Objects;

/**
 * Identity of one side of a chat connection - resolved once, during ticket issuance (a normal
 * authenticated REST call, where AuthenticatedUser/AuthenticatedStaff are available), then
 * carried through the Redis ticket and the WebSocket session attributes for the rest of the
 * connection's life (neither request-scoped bean exists during WS message handling).
 *
 * equals/hashCode are on (type, refId) only - name is display-only. This lets the same person
 * connected from two tabs/devices still count as one call participant in a Set.
 */
@Getter
public class ChatParticipant {
    private final ChatSenderType type;
    private final Long refId;
    private final String name;

    @JsonCreator
    public ChatParticipant(@JsonProperty("type") ChatSenderType type,
                            @JsonProperty("refId") Long refId,
                            @JsonProperty("name") String name) {
        this.type = type;
        this.refId = refId;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChatParticipant other)) return false;
        return type == other.type && Objects.equals(refId, other.refId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, refId);
    }
}
