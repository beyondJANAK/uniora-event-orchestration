package com.uniora.ems.chat;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Validates the one-time ticket (see ChatTicketService) on the WS handshake and stashes the
 * resolved ChatParticipant + eventId into the session attributes. This runs once per connection
 * - request-scoped beans (AuthenticatedUser/AuthenticatedStaff) don't exist here, so identity
 * must already be baked into the ticket by the REST endpoint that issued it.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatHandshakeInterceptor implements HandshakeInterceptor {

    public static final String ATTR_EVENT_ID = "eventId";
    public static final String ATTR_PARTICIPANT = "participant";

    private final ChatTicketService chatTicketService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                    WebSocketHandler wsHandler, Map<String, Object> attributes) {
        log.info("Chat WS handshake attempt: {}", request.getURI());

        Long eventIdFromPath = extractEventIdFromPath(request);
        if (eventIdFromPath == null) {
            log.warn("Chat WS handshake rejected (bad path, no numeric eventId segment): {}", request.getURI());
            response.setStatusCode(org.springframework.http.HttpStatus.BAD_REQUEST);
            return false;
        }

        String ticket = extractTicketParam(request);
        if (ticket == null) {
            log.warn("Chat WS handshake rejected (no ticket query param): {}", request.getURI());
            response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
            return false;
        }

        Optional<ChatTicket> resolved = chatTicketService.consume(ticket);
        if (resolved.isEmpty()) {
            log.warn("Chat WS handshake rejected (ticket not found/expired/already used): eventId={}", eventIdFromPath);
            response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
            return false;
        }
        if (!resolved.get().getEventId().equals(eventIdFromPath)) {
            log.warn("Chat WS handshake rejected (ticket was issued for a different event): ticketEventId={}, pathEventId={}",
                    resolved.get().getEventId(), eventIdFromPath);
            response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
            return false;
        }

        attributes.put(ATTR_EVENT_ID, eventIdFromPath);
        attributes.put(ATTR_PARTICIPANT, resolved.get().getParticipant());
        log.info("Chat WS handshake accepted: eventId={}, participant={}:{}",
                eventIdFromPath, resolved.get().getParticipant().getType(), resolved.get().getParticipant().getRefId());
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            log.warn("Chat WS handshake failed: {}", exception.getMessage());
        }
    }

    private Long extractEventIdFromPath(ServerHttpRequest request) {
        // Path is .../ws/rooms/{eventId}
        List<String> segments = UriComponentsBuilder.fromUri(request.getURI()).build().getPathSegments();
        if (segments.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(segments.get(segments.size() - 1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String extractTicketParam(ServerHttpRequest request) {
        List<String> values = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().get("ticket");
        return values == null || values.isEmpty() ? null : values.get(0);
    }
}
