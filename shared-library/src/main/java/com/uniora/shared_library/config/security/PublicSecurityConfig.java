package com.uniora.shared_library.config.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * When security.jwt.enabled=false, SecurityConfig's filter chain bean never registers — but
 * spring-boot-starter-security is still on the classpath (via this module), so Spring Boot's
 * default auto-configuration steps in with its OWN filter chain that requires auth on everything.
 * This explicitly registers a permit-all chain instead, so "disabled" actually means public.
 */
@Configuration
@EnableWebSecurity
@ConditionalOnProperty(name = "security.jwt.enabled", havingValue = "false")
public class PublicSecurityConfig {

    @Bean
    public SecurityFilterChain publicSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
