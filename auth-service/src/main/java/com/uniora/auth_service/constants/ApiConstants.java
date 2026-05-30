package com.uniora.auth_service.constants;

public class ApiConstants {
    public static final String API_VERSION = "/api/v1";

    public static class Auth {
        public static final String LOGIN = "/login";
        public static final String REGISTER = "/register";
        public static final String LOGOUT = "/logout";
        public static final String REFRESH_TOKEN = "/refresh-token";
        public static final String FORGOT_PASSWORD = "/forgot-password";
        public static final String SET_PASSWORD = "/set-password";
        public static final String CHANGE_PASSWORD = "/change-password";
    }

    public static class User {
        public static final String USER_URL = API_VERSION + "/user";
    }

    public static class Admin {
        public static final String ADMIN_URL = API_VERSION + "/admin";
        public static final String USERS = "/users";
        public static final String CHANGE_ROLE = "/change-role";
        public static final String TOGGLE_STATUS = "/toggle-status";
        public static final String RESET_PASSWORD = "/reset-password";
    }

    public static class Generic {
        public static final String FILTER = "/filter";
        public static final String FETCH_BY_ID = "/{id}";
        public static final String LIST = "/list";
        public static final String DROPDOWN = "/dropdown";
    }
}
