package com.uniora.ems.config;

import com.uniora.ems.chat.ChatHandshakeInterceptor;
import com.uniora.ems.chat.ChatWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class ChatWebSocketConfig implements WebSocketConfigurer {

    private final ChatWebSocketHandler chatWebSocketHandler;
    private final ChatHandshakeInterceptor chatHandshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Allow any origin here rather than pinning to a single configured frontend URL: an
        // exact origin mismatch (different port during local dev, a LAN/mobile test URL, a
        // deployed domain that doesn't match app.frontend-url) makes Spring reject the
        // handshake outright with a 403 before ChatHandshakeInterceptor.beforeHandshake even
        // runs - so a perfectly valid ticket never gets a chance to be checked. The ticket
        // itself (single-use, 30s TTL, bound to a specific verified participant+event) is
        // already the real access control for this endpoint, so a permissive origin here adds
        // no actual exposure - it matches the same wildcard-by-default CORS philosophy already
        // used for the gateway's HTTP routes (see gateway.yaml's CORS_ALLOWED_ORIGINS).
        registry.addHandler(chatWebSocketHandler, "/ws/rooms/{eventId}")
                .addInterceptors(chatHandshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }

    // Default container idle timeout is effectively "none" - a connection that dies without a
    // clean close frame (network partition, laptop sleep, phone losing signal) would otherwise
    // stay registered indefinitely, occupying a call slot and potentially the PTT lock until the
    // TCP stack itself gives up (which can take minutes). The frontend sends an app-level
    // keepalive every 20s (see use-event-room.ts's heartbeatTimer); 60s gives it a couple of
    // missed beats of slack before the container calls afterConnectionClosed and
    // ChatSessionRegistry cleans up.
    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        container.setMaxSessionIdleTimeout(60_000L);
        return container;
    }
}
