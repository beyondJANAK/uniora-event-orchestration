package com.uniora.gateway.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.uniora.gateway.dto.GatewayErrorResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.cloud.gateway.support.ServiceUnavailableException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.util.concurrent.TimeoutException;

@Slf4j
@Order(-2)
@Component
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {

        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        // Unwrap nested exceptions (ReactiveException wrapping the real cause)
        Throwable cause = unwrap(ex);

        String path = exchange.getRequest().getURI().getPath();
        String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-Id");

        HttpStatus status;
        String error;
        String message;

        if (cause instanceof CallNotPermittedException cbEx) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            error = "Circuit Breaker Open";
            message = String.format(
                    "Service is temporarily unavailable (circuit breaker '%s' is open). Please retry later.",
                    cbEx.getCausingCircuitBreakerName());
            log.warn("[{}] Circuit breaker OPEN: path={} cb={}",
                    traceId, path, cbEx.getCausingCircuitBreakerName());
        }

        else if (cause instanceof ServiceUnavailableException) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            error = "Service Unavailable";
            message = "The downstream service is currently unavailable. Please try again later.";
            log.error("[{}] Service unavailable: path={} reason={}", traceId, path, cause.getMessage());
        }

        else if (cause instanceof NotFoundException) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            error = "Service Not Found";
            message = "The requested service could not be located in the service registry.";
            log.error("[{}] Service not found: path={} reason={}", traceId, path, cause.getMessage());
        }

        else if (cause instanceof ConnectException || cause instanceof WebClientRequestException) {
            status = HttpStatus.BAD_GATEWAY;
            error = "Bad Gateway";
            message = "Unable to connect to the downstream service.";
            log.error("[{}] Connection error: path={} reason={}", traceId, path, cause.getMessage());
        }

        else if (cause instanceof TimeoutException
                || cause instanceof io.netty.handler.timeout.ReadTimeoutException
                || cause instanceof io.netty.handler.timeout.WriteTimeoutException) {
            status = HttpStatus.GATEWAY_TIMEOUT;
            error = "Gateway Timeout";
            message = "The downstream service did not respond within the allowed time.";
            log.error("[{}] Timeout: path={} reason={}", traceId, path, cause.getMessage());
        }

        else if (cause instanceof WebClientResponseException wcEx) {
            status = HttpStatus.valueOf(wcEx.getStatusCode().value());
            error = status.getReasonPhrase();
            message = wcEx.getMessage();
            log.error("[{}] Downstream HTTP error: path={} status={}",
                    traceId, path, wcEx.getStatusCode().value());
        }

        else if (cause instanceof ResponseStatusException rsEx) {
            status = HttpStatus.valueOf(rsEx.getStatusCode().value());
            error = status.getReasonPhrase();
            message = rsEx.getReason() != null ? rsEx.getReason() : status.getReasonPhrase();

            // Rate limit exceeded comes as 429 ResponseStatusException
            if (status == HttpStatus.TOO_MANY_REQUESTS) {
                message = "Rate limit exceeded. Please slow down and try again.";
                log.warn("[{}] Rate limit exceeded: path={}", traceId, path);
            } else {
                log.error("[{}] Response status exception: path={} status={}",
                        traceId, path, status.value());
            }
        }

        else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            error = "Internal Server Error";
            message = "An unexpected error occurred at the gateway.";
            log.error("[{}] Unhandled exception: path={}", traceId, path, cause);
        }

        return writeErrorResponse(exchange, status, error, message, path, traceId);
    }

    /**
     * Unwrap reactive wrapper exceptions to get the real cause.
     */
    private Throwable unwrap(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null
                && cause.getClass().getName().contains("ReactiveException")) {
            cause = cause.getCause();
        }
        return cause;
    }

    private Mono<Void> writeErrorResponse(ServerWebExchange exchange,
                                           HttpStatus status,
                                           String error,
                                           String message,
                                           String path,
                                           String traceId) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        if (status == HttpStatus.SERVICE_UNAVAILABLE) {
            response.getHeaders().set("Retry-After", "30");
        }
        if (status == HttpStatus.TOO_MANY_REQUESTS) {
            response.getHeaders().set("Retry-After", "5");
        }

        GatewayErrorResponse body = GatewayErrorResponse.of(
                status.value(), error, message, path, traceId);

        try {
            byte[] bytes = MAPPER.writeValueAsBytes(body);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize error response", e);
            return response.setComplete();
        }
    }
}
