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
            "/api/v1/master/**",
            "/api/v1/events/search",
            "/api/v1/events/featured",
            "/api/v1/events/upcoming",
            "/api/v1/events/*/public",
            "/api/v1/events/*/feedback",
            "/api/v1/events/*/feedback/summary",
            // Payment gateway callbacks - eSewa/Khalti redirect the customer's browser directly
            // here, with no Uniora auth token attached. Verification happens inside the handler
            // itself (signature + status-check), not via the shared JWT gate.
            "/api/v1/bookings/payment/**",
            "/api/v1/staff-access",
            "/api/v1/staff-access/accept",
            "/api/v1/staff-access/decline",
            // Staff (volunteer/manager/gate-keeper) endpoints authenticate via their own
            // OTP-issued session token, validated by event-management-service's own
            // StaffAuthInterceptor - not the shared user JWT gate.
            "/api/v1/staff/**",
            // Event chat room WebSocket handshake - authenticated by its own one-time ticket
            // (ChatHandshakeInterceptor/ChatTicketService), not the shared JWT gate.
            "/ws/**",
            "/actuator/**",
            "/public/**",
            "/error"
    };
}
