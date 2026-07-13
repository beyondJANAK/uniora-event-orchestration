package com.uniora.ems.config;

import com.uniora.shared_library.config.security.jwt.JwtService;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Validates the staff session token for {@code /api/v1/staff/**} endpoints (excluding the
 * login endpoints themselves). Runs independently of the shared JwtAuthFilter/AuthInterceptor -
 * staff tokens are never processed by those, by design (see JwtAuthFilter.isAccessToken usage).
 */
@Component
@RequiredArgsConstructor
public class StaffAuthInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;
    private final AuthenticatedStaff authenticatedStaff;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing staff session token.");
        }
        String token = authHeader.substring(7);

        if (jwtService.isTokenBlacklisted(token)) {
            throw new UnauthorizedException("Staff session has been revoked.");
        }
        if (jwtService.isTokenExpired(token)) {
            throw new UnauthorizedException("Staff session has expired.");
        }

        Claims claims = jwtService.validateToken(token);
        if (!"staff".equals(claims.get("type", String.class))) {
            throw new AccessDeniedException("This endpoint requires a staff session.");
        }

        authenticatedStaff.setStaffIdentityId(Long.valueOf(claims.getId()));
        authenticatedStaff.setEmail(claims.getSubject());
        return true;
    }
}
