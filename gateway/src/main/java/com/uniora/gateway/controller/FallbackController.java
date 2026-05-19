package com.uniora.gateway.controller;

import com.uniora.gateway.dto.GatewayErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/{serviceName}")
    public ResponseEntity<GatewayErrorResponse> serviceFallback(
            @PathVariable String serviceName,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId,
            ServerHttpRequest request) {

        String originalPath = request.getHeaders().getFirst("X-Forwarded-Path");
        String method = request.getMethod() != null ? request.getMethod().name() : "UNKNOWN";

        log.warn("[{}] Fallback triggered: service={} method={} originalPath={}",
                traceId, serviceName, method, originalPath);

        GatewayErrorResponse body = GatewayErrorResponse.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.SERVICE_UNAVAILABLE.value())
                .error("Service Unavailable")
                .message(String.format(
                        "%s is temporarily unavailable. Please retry shortly.",
                        formatServiceName(serviceName)))
                .path(originalPath != null ? originalPath : "/fallback/" + serviceName)
                .traceId(traceId)
                .service(serviceName)
                .build();

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .header("Retry-After", "30")
                .body(body);
    }

    private String formatServiceName(String raw) {
        if (raw == null || raw.isBlank()) return "Service";
        String[] parts = raw.split("-");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                sb.append(Character.toUpperCase(part.charAt(0)))
                  .append(part.substring(1))
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }
}
