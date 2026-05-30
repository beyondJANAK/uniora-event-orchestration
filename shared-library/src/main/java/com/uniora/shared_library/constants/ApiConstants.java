package com.uniora.shared_library.constants;

public class ApiConstants {
    public static final String PUBLIC = "/public";

    public static class Generic {
        public static final String FETCH_BY_ID = "/{id}";
        public static final String PAGE = "/page";
        public static final String DROPDOWN = "/dropdown";
        public static final String PREVIEW = FETCH_BY_ID + "/preview";
        public static final String UPDATE = FETCH_BY_ID + "/update";
        public static final String TOGGLE = FETCH_BY_ID + "/toggle";
        public static final String DELETE = FETCH_BY_ID + "/delete";
    }

}
