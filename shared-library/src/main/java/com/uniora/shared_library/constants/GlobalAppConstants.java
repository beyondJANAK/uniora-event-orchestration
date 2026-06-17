package com.uniora.shared_library.constants;

public class GlobalAppConstants {

    public static final String HEADER_NAME_URN = "URN";
    public static final String PARAM_NAME_ID = "id";
    public static final String PARAM_NAME_TYPE= "type";
    public static final String NOT_NULL = "NotNull";
    public static final String NOT_BLANK = "NotBlank";
    public static final String NOT_EMPTY = "NOtEmpty";
    public static final String REQUEST = "request received";

    public static String[] WHITELISTED_URLS = {
            "/v3/api-docs/**", "/v3/api-docs.yaml",
            "/swagger-ui/**", "/swagger-ui.html",
            "/api/v1/login", "/api/v1/register",
            "/api/v1/refresh-token", "/api/v1/forgot-password",
            "/api/v1/set-password", "/api/v1/verify-email",
            "/public/api/v1/**",
            "/api/v1/internal/**",
            "/api/v1/files/**",
            "/actuator/health",
            "/public/**",
            "/error"
    };
}
