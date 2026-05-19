package com.uniora.gateway.health;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component("circuitBreakers")
@RequiredArgsConstructor
public class CircuitBreakerHealthIndicator implements HealthIndicator {

    private final CircuitBreakerRegistry registry;

    @Override
    public Health health() {
        Map<String, Object> details = new HashMap<>();
        boolean anyOpen = false;

        for (CircuitBreaker cb : registry.getAllCircuitBreakers()) {
            CircuitBreaker.State state = cb.getState();
            CircuitBreaker.Metrics metrics = cb.getMetrics();

            Map<String, Object> cbInfo = Map.of(
                    "state", state.name(),
                    "failureRate", metrics.getFailureRate() + "%",
                    "slowCallRate", metrics.getSlowCallRate() + "%",
                    "bufferedCalls", metrics.getNumberOfBufferedCalls(),
                    "failedCalls", metrics.getNumberOfFailedCalls(),
                    "notPermittedCalls", metrics.getNumberOfNotPermittedCalls()
            );

            details.put(cb.getName(), cbInfo);

            if (state == CircuitBreaker.State.OPEN) {
                anyOpen = true;
            }
        }

        Health.Builder builder = anyOpen ? Health.down() : Health.up();
        return builder.withDetails(details).build();
    }
}
