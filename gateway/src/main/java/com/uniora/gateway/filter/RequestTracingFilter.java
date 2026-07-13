package com.uniora.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
public class RequestTracingFilter implements GlobalFilter, Ordered {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String START_TIME_ATTR = "requestStartTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String traceId = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }

        final String tid = traceId;

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header(TRACE_ID_HEADER, tid)
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();

        mutatedExchange.getAttributes().put(START_TIME_ATTR, System.currentTimeMillis());

        mutatedExchange.getResponse().beforeCommit(() -> {
            HttpHeaders headers = mutatedExchange.getResponse().getHeaders();
            headers.set(TRACE_ID_HEADER, tid);
            headers.remove(HttpHeaders.CONTENT_LENGTH);
            return Mono.empty();
        });

        log.info("[{}] >>> {} {} from={}",
                tid,
                mutatedRequest.getMethod(),
                mutatedRequest.getURI().getPath(),
                mutatedRequest.getRemoteAddress());

        return chain.filter(mutatedExchange)
                .doFinally(signalType -> {
                    Long startTime = mutatedExchange.getAttribute(START_TIME_ATTR);
                    long duration = startTime != null ? System.currentTimeMillis() - startTime : -1;

                    log.info("[{}] <<< {} {} status={} duration={}ms",
                            tid,
                            mutatedRequest.getMethod(),
                            mutatedRequest.getURI().getPath(),
                            mutatedExchange.getResponse().getStatusCode(),
                            duration);
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}