package com.uniora.ems.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

// The Redis-stored payload behind a one-time WebSocket handshake ticket.
@Getter
public class ChatTicket {
    private final Long eventId;
    private final ChatParticipant participant;

    @JsonCreator
    public ChatTicket(@JsonProperty("eventId") Long eventId,
                       @JsonProperty("participant") ChatParticipant participant) {
        this.eventId = eventId;
        this.participant = participant;
    }
}
