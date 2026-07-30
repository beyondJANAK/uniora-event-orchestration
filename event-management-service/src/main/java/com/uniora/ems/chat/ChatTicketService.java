package com.uniora.ems.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uniora.ems.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Issues short-lived, single-use tickets that let the browser open the chat WebSocket without
 * ever putting the real JWT in a URL/handshake query string (which would land in access logs).
 * A REST call (authenticated the normal way) resolves the caller's identity and mints a ticket;
 * the WS handshake then only has to trust Redis, not re-run the auth checks itself.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatTicketService {

    private static final String TICKET_PREFIX = "chat:ws:ticket:";
    private static final Duration TICKET_TTL = Duration.ofSeconds(30);

    private final RedisService redisService;
    private final ObjectMapper objectMapper;

    public String issue(Long eventId, ChatParticipant participant) {
        String ticket = UUID.randomUUID().toString();
        try {
            String json = objectMapper.writeValueAsString(new ChatTicket(eventId, participant));
            redisService.set(TICKET_PREFIX + ticket, json, TICKET_TTL);
            return ticket;
        } catch (Exception e) {
            throw new IllegalStateException("Could not issue chat room ticket", e);
        }
    }

    // Single-use: deletes the ticket as soon as it's read, valid or not.
    public Optional<ChatTicket> consume(String ticket) {
        if (ticket == null || ticket.isBlank()) {
            return Optional.empty();
        }
        String key = TICKET_PREFIX + ticket;
        String json = redisService.get(key);
        redisService.delete(key);
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, ChatTicket.class));
        } catch (Exception e) {
            log.warn("Malformed chat ticket payload: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
