package com.uniora.gateway.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.event.CircuitBreakerOnStateTransitionEvent;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ResilienceConfig {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @PostConstruct
    public void registerStateTransitionListeners() {
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(cb ->
                cb.getEventPublisher()
                        .onStateTransition(this::onStateTransition)
                        .onFailureRateExceeded(event ->
                                log.warn("CB [{}] failure-rate exceeded: {}%",
                                        event.getCircuitBreakerName(), event.getFailureRate()))
                        .onSlowCallRateExceeded(event ->
                                log.warn("CB [{}] slow-call-rate exceeded: {}%",
                                        event.getCircuitBreakerName(), event.getSlowCallRate()))
                        .onError(event ->
                                log.debug("CB [{}] recorded error: {}",
                                        event.getCircuitBreakerName(),
                                        event.getThrowable().getClass().getSimpleName()))
        );
    }

    private void onStateTransition(CircuitBreakerOnStateTransitionEvent event) {
        log.info("Circuit Breaker [{}] transitioned: {} → {}",
                event.getCircuitBreakerName(),
                event.getStateTransition().getFromState(),
                event.getStateTransition().getToState());
    }

    /**
     * This fixes the "No timeLimiterConfig found" warning.
     * Spring Cloud Circuit Breaker doesn't read resilience4j.timelimiter YAML
     * for the reactive factory — it needs this Customizer bean instead.
     */
    @Bean
    public Customizer<ReactiveResilience4JCircuitBreakerFactory> defaultCustomizer() {
        return factory -> {
            // Default for all circuit breakers
            factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                    .circuitBreakerConfig(circuitBreakerRegistry.getConfiguration(id)
                            .orElse(CircuitBreakerConfig.ofDefaults()))
                    .timeLimiterConfig(TimeLimiterConfig.custom()
                            .timeoutDuration(Duration.ofSeconds(10))
                            .build())
                    .build());

            // Custom timeout for order service (heavier operations)
            factory.configure(builder -> builder
                    .timeLimiterConfig(TimeLimiterConfig.custom()
                            .timeoutDuration(Duration.ofSeconds(15))
                            .build()), "orderServiceCB");
        };
    }
}