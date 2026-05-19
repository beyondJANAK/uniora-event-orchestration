package com.uniora.shared_library.constants;

public class ApiConstants {
    public static final String API_VERSION_V1 = "/api/v1";
    public static final String PUBLIC = "/public";

    public static class Generic {
        public static final String BY_ID = "/{id}";
        public static final String PAGE = "/page";
        public static final String PREVIEW = BY_ID + "/preview";
        public static final String UPDATE = BY_ID + "/update";
        public static final String TOGGLE = BY_ID + "/toggle";
        public static final String DELETE = BY_ID + "/delete";
    }

}
