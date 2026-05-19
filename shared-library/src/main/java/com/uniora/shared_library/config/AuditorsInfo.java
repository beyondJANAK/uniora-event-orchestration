//package com.uniora.shared_library.config;
//
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.domain.AuditorAware;
//import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
//import org.springframework.security.core.context.SecurityContextHolder;
//
//import java.util.Optional;
//
//@Configuration
//@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
//@RequiredArgsConstructor
//class AuditorsInfo {
//
//    private final AuthenticatedUser authenticatedUser;
//
//    @Bean
//    public AuditorAware<Long> auditorProvider() {
//        return () -> {
//            var auth = SecurityContextHolder.getContext().getAuthentication();
//            if (auth == null || auth.getPrincipal() == null || "anonymousUser".equals(auth.getPrincipal())) {
//                return Optional.empty();
//            }
//            return Optional.ofNullable(authenticatedUser.getId());
//        };
//    }
//}