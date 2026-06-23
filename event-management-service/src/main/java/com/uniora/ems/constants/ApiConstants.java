package com.uniora.ems.constants;

import com.uniora.shared_library.constants.GlobalApiConstants;

public class ApiConstants extends GlobalApiConstants {

    public static class Event {
        public static final String EVENTS_URL = API_VERSION + "/events";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String MY_EVENTS = "/my-events";
        public static final String PUBLISH = Generic.FETCH_BY_ID + "/publish";
        public static final String CANCEL = Generic.FETCH_BY_ID + "/cancel";
        public static final String SEARCH = "/search";
        public static final String PUBLIC_DETAIL = Generic.FETCH_BY_ID + "/public";
        public static final String FEATURED = "/featured";
        public static final String UPCOMING = "/upcoming";
    }

    public static class Venue {
        public static final String VENUES_URL = API_VERSION + "/venues";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String MY_VENUES = "/my-venues";
        public static final String SEARCH = "/search";
    }

    public static class Ticket {
        public static final String TICKETS_URL = API_VERSION + "/events/{eventId}/tickets";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String TOGGLE = Generic.TOGGLE;
        public static final String SUMMARY = "/summary";
    }

    public static class Staff {
        public static final String STAFF_URL = API_VERSION + "/events/{eventId}/staff";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String REMOVE = Generic.FETCH_BY_ID + "/remove";
        public static final String RESEND = Generic.FETCH_BY_ID + "/resend";
        public static final String SEARCH_USER = "/search-user";
        public static final String UPDATE_DATES = Generic.FETCH_BY_ID + "/dates";
        public static final String UPDATE_ROLE = Generic.FETCH_BY_ID + "/role";
    }

    public static class StaffAccess {
        public static final String STAFF_ACCESS_URL = API_VERSION + "/staff-access";
        public static final String ACCEPT = "/accept";
        public static final String DECLINE = "/decline";
    }

    public static class Image {
        public static final String IMAGES_URL = API_VERSION + "/events/{eventId}/images";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String REORDER = "/reorder";
    }

    public static class Schedule {
        public static final String SCHEDULE_URL = API_VERSION + "/events/{eventId}/schedule";
        public static final String BY_ID = Generic.FETCH_BY_ID;
    }

    public static class Faq {
        public static final String FAQS_URL = API_VERSION + "/events/{eventId}/faqs";
        public static final String BY_ID = Generic.FETCH_BY_ID;
    }

    public static class Analytics {
        public static final String ANALYTICS_URL = API_VERSION + "/events/{eventId}/analytics";
        public static final String SUMMARY = "/summary";
        public static final String SALES_TREND = "/sales-trend";
        public static final String CHECKIN_STATS = "/checkin-stats";
    }

    public static class AdminEvent {
        public static final String ADMIN_EVENTS_URL = API_VERSION + "/admin/events";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String FEATURE = Generic.FETCH_BY_ID + "/feature";
        public static final String STATUS = Generic.FETCH_BY_ID + "/status";
    }

    public static class AdminMaster {
        public static final String ADMIN_MASTER_URL = API_VERSION + "/admin/master";
        public static final String EVENT_TYPES = "/event-types";
        public static final String EVENT_CATEGORIES = "/event-categories";
        public static final String VENUE_TYPES = "/venue-types";
        public static final String SEAT_TYPES = "/seat-types";
        public static final String TICKET_CATEGORIES = "/ticket-categories";
        public static final String CURRENCIES = "/currencies";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String TOGGLE = Generic.TOGGLE;
        public static final String LIST = "/list";
    }

    public static class Master {
        public static final String MASTER_URL = API_VERSION + "/master";
        public static final String EVENT_TYPES = "/event-types";
        public static final String EVENT_CATEGORIES = "/event-categories";
        public static final String VENUE_TYPES = "/venue-types";
        public static final String SEAT_TYPES = "/seat-types";
        public static final String TICKET_CATEGORIES = "/ticket-categories";
        public static final String CURRENCIES = "/currencies";
    }
}
