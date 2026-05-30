package com.uniora.auth_service.constants;

public class AppConstants {
    public static String[] WHITELISTED_URLS = {
            "/v3/api-docs/**", "/v3/api-docs.yaml",
            "/swagger-ui/**", "/swagger-ui.html",
            "/api/v1/login", "/api/v1/register",
            "/api/v1/refresh-token", "/api/v1/forgot-password",
            "/api/v1/set-password",
            "/public/api/v1/**",
            "/actuator/health"
    };
}
