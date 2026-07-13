package com.uniora.auth_service.constants;

import com.uniora.shared_library.constants.GlobalApiConstants;

public class ApiConstants extends GlobalApiConstants {
    public static class Auth {
        public static final String LOGIN = "/login";
        public static final String REGISTER = "/register";
        public static final String LOGOUT = "/logout";
        public static final String REFRESH_TOKEN = "/refresh-token";
        public static final String FORGOT_PASSWORD = "/forgot-password";
        public static final String SET_PASSWORD = "/set-password";
        public static final String VERIFY_EMAIL = "/verify-email";
        public static final String CHANGE_PASSWORD = "/change-password";
    }

    public static class User {
        public static final String USER_URL = API_VERSION + "/user";
        public static final String PROFILE = "/profile";
    }

    public static class Admin {
        public static final String ADMIN_URL = API_VERSION + "/admin";
        public static final String USERS = "/users";
        public static final String USERS_DROPDOWN = USERS + "/dropdown";
        public static final String USER_BY_ID = USERS + Generic.FETCH_BY_ID;
        public static final String DELETE_USER = USERS + "/{id}";
        public static final String RESET_PASSWORD = USERS + "/reset-password";
        public static final String CHANGE_ROLE = "/change-role";
        public static final String TOGGLE_STATUS_USER_STATUS = USERS + "/{id}/toggle-status";
        public static final String CREATE_USER = USERS + "/create";
        public static final String ORGANIZERS = "/organizers";
        public static final String ORGANIZER_BY_ID = ORGANIZERS + Generic.FETCH_BY_ID;
        public static final String TOGGLE_ORGANIZERS_APPROVAL = ORGANIZERS + "/approval";
    }

    public static class Audit {
        public static final String AUDIT_PATH = "/audit-logs";
        public static final String LOG_HISTORY = "/history";
    }
}
