package com.uniora.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.uniora.gateway.dto.GatewayErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private static final List<String> OPEN_PATHS = List.of(
            "/auth/",
            "/fallback/",
            "/actuator/"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (isOpenPath(path)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or invalid Authorization header: path={}", path);
            return writeUnauthorized(exchange, path, "Missing or invalid Authorization header.");
        }

        String token = authHeader.substring(7);

        // ── TODO: Replace with real JWT validation (Keycloak, etc.) ─────
        if (!isValidToken(token)) {
            log.warn("Token validation failed: path={}", path);
            return writeUnauthorized(exchange, path, "Invalid or expired token.");
        }

        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-Auth-User-Id", extractUserId(token))
                .header("X-Auth-Roles", extractRoles(token))
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }

    private boolean isOpenPath(String path) {
        return OPEN_PATHS.stream().anyMatch(path::startsWith);
    }

    /**
     * Returns a proper JSON 401 response instead of an empty body.
     */
    private Mono<Void> writeUnauthorized(ServerWebExchange exchange, String path, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-Id");
        GatewayErrorResponse body = GatewayErrorResponse.of(
                401, "Unauthorized", message, path, traceId);

        try {
            byte[] bytes = MAPPER.writeValueAsBytes(body);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize 401 response", e);
            return response.setComplete();
        }
    }

    // ── Placeholder JWT methods — replace with your implementation ──────

    private boolean isValidToken(String token) {
        return token != null && !token.isBlank();
    }

    private String extractUserId(String token) {
        return "extracted-user-id";
    }

    private String extractRoles(String token) {
        return "ROLE_USER";
    }
}
