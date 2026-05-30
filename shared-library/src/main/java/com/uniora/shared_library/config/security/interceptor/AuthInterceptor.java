package com.uniora.shared_library.config.security.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.dto.AuthenticatedDetail;
import com.uniora.shared_library.exception.BadRequestException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(name = "security.jwt.enabled", havingValue = "true", matchIfMissing = true)
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthenticatedUser authenticatedUser;
    private final Gson gson;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) throws Exception {
        String urn = request.getHeader("URN");
        if (urn == null || urn.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing required header: urn");
            throw new BadRequestException("Missing URN header.");
        }
        String deviceId = request.getHeader("deviceId");
        if (deviceId == null || !(deviceId.startsWith("MBL_") || !deviceId.startsWith("WEB_") || !deviceId.equals("UNKNOWN_"))) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid deviceId: must start with MBL_ or WEB_");
            throw new BadRequestException("Invalid deviceId: must start with MBL_ or WEB_");
        }

        authenticatedUser.setDeviceId(deviceId);
        authenticatedUser.setClientType(deviceId.split("_")[0]);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            AuthenticatedDetail detail = objectMapper.readValue(
                    gson.toJson(authentication.getPrincipal()), AuthenticatedDetail.class);
            authenticatedUser.setId(detail.getId());
            authenticatedUser.setUsername(detail.getUsername());
            authenticatedUser.setEmail(detail.getEmail());
            authenticatedUser.setRole(detail.getRole());
            authenticatedUser.setScopes(detail.getScopes());
            authenticatedUser.setUserType(detail.getUserType());
            authenticatedUser.setUserTypeId(detail.getUserTypeId());
            authenticatedUser.setAccessToken(detail.getAccessToken());
        }
        return true;
    }
}
