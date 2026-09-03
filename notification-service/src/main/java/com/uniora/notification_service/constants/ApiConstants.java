package com.uniora.notification_service.constants;

import com.uniora.shared_library.constants.GlobalApiConstants;

public class ApiConstants extends GlobalApiConstants {

    public static class Template {
        public static final String TEMPLATE_URL = API_VERSION + "/templates";
        public static final String PAGE = "/page";
        public static final String BY_ID = "/by-id";
        public static final String UPDATE = "/update";
        public static final String TOGGLE = "/toggle";
        public static final String DELETE = "/delete";
        public static final String DROPDOWN = "/dropdown";
        public static final String PREVIEW = "/preview-email";
    }

    public static class Notification {
        public static final String NOTIFICATION_URL = API_VERSION + "/notifications";
        public static final String PAGE = "/page";
        public static final String MARK_READ = "/read";
        public static final String READ_ALL = "/read-all";
    }

    public static class StaffNotification {
        public static final String STAFF_NOTIFICATION_URL = API_VERSION + "/staff/notifications";
        public static final String PAGE = "/page";
        public static final String MARK_READ = "/read";
        public static final String READ_ALL = "/read-all";
    }

    public static class Admin {
        public static final String ADMIN_URL = API_VERSION + "/admin/notifications";
        public static final String PAGE = "/page";
        public static final String SEND = "/send";
    }
}
