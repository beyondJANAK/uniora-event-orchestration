package com.uniora.ems.constants;

import com.uniora.shared_library.constants.GlobalApiConstants;

public class ApiConstants extends GlobalApiConstants {

    public static class Event {
        public static final String EVENTS_URL = API_VERSION + "/events";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String MY_EVENTS = "/my-events";
        public static final String CLONE = "/my-events/{id}/clone";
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
        public static final String TOGGLE_SCAN = Generic.FETCH_BY_ID + "/scan-permission";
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

    public static class Checkin {
        public static final String SCAN_URL = API_VERSION + "/staff/events/{eventId}/scan";
    }

    public static class AdminEvent {
        public static final String ADMIN_EVENTS_URL = API_VERSION + "/admin/events";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String FEATURE = Generic.FETCH_BY_ID + "/feature";
        public static final String STATUS = Generic.FETCH_BY_ID + "/status";
        public static final String APPROVE = Generic.FETCH_BY_ID + "/approve";
        public static final String REJECT = Generic.FETCH_BY_ID + "/reject";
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

    public static class Booking {
        public static final String BOOKINGS_URL = API_VERSION + "/bookings";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String MY = "/my";
        public static final String INITIATE_PAYMENT = Generic.FETCH_BY_ID + "/initiate-payment";
        public static final String RECEIPT = Generic.FETCH_BY_ID + "/receipt";
        public static final String CANCEL = Generic.FETCH_BY_ID + "/cancel";
        public static final String TRANSFER = Generic.FETCH_BY_ID + "/transfer";
        public static final String PAYMENT_CALLBACK = "/payment/{gateway}/callback/{txn}/{outcome}";
    }

    public static class Feedback {
        public static final String FEEDBACK_URL = API_VERSION + "/events/{eventId}/feedback";
        public static final String SUMMARY = "/summary";
        // Separate from the (public, whitelisted) GET on FEEDBACK_URL so the whitelist's
        // path-only matching can't accidentally permit unauthenticated submissions too.
        public static final String SUBMIT = "/submit";
    }

    public static class OrganizerRevenue {
        public static final String REVENUE_SUMMARY_URL = API_VERSION + "/organizer/revenue/summary";
        public static final String ALL_BOOKINGS_URL = API_VERSION + "/organizer/revenue/bookings";
        public static final String EVENT_BOOKINGS_URL = API_VERSION + "/organizer/revenue/events/{eventId}/bookings";
        public static final String PAYOUT_HISTORY_URL = API_VERSION + "/organizer/revenue/payouts";
        public static final String PAYOUT_ACCOUNT_URL = API_VERSION + "/organizer/payout-account";
    }

    public static class AdminStaff {
        public static final String ADMIN_STAFF_URL = API_VERSION + "/admin/staff";
        public static final String BY_ID = Generic.FETCH_BY_ID;
    }

    public static class AdminBooking {
        public static final String ADMIN_BOOKINGS_URL = API_VERSION + "/admin/bookings";
        public static final String ADMIN_BOOKING_REFUND = API_VERSION + "/admin/bookings/{id}/refund";
        public static final String PLATFORM_SETTINGS_URL = API_VERSION + "/admin/platform-settings";
        public static final String ORGANIZER_EARNINGS_URL = API_VERSION + "/admin/organizers/{organizerId}/earnings";
        public static final String ORGANIZER_PAYOUTS_URL = API_VERSION + "/admin/organizers/{organizerId}/payouts";
    }

    public static class AdminDashboard {
        public static final String ADMIN_DASHBOARD_URL = API_VERSION + "/admin/dashboard";
    }

    public static class OrganizerDashboard {
        public static final String ORGANIZER_DASHBOARD_URL = API_VERSION + "/organizer/dashboard";
    }

    public static class VolunteerTask {
        public static final String TASKS_URL = API_VERSION + "/events/{eventId}/tasks";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String ASSIGN = Generic.FETCH_BY_ID + "/assign";
        public static final String STATUS = Generic.FETCH_BY_ID + "/status";
        public static final String STAFF_TASKS_URL = API_VERSION + "/staff/me/tasks";
        public static final String STAFF_TASK_STATUS = API_VERSION + "/staff/tasks/{taskId}/status";
    }

    public static class EventClone {
        public static final String CLONE_URL = API_VERSION + "/my-events/{id}/clone";
    }

    public static class BookingTransfer {
        public static final String TRANSFER_URL = API_VERSION + "/bookings/{id}/transfer";
    }

    public static class DiscountCode {
        public static final String DISCOUNT_CODES_URL = API_VERSION + "/discount-codes";
        public static final String BY_ID = Generic.FETCH_BY_ID;
        public static final String VALIDATE = "/validate";
    }

    public static class Waitlist {
        public static final String WAITLIST_URL = API_VERSION + "/events/{eventId}/waitlist";
        public static final String MY_WAITLIST_URL = API_VERSION + "/waitlist/my";
        public static final String COUNT = "/count";
    }

    public static class Room {
        public static final String ORGANIZER_ROOM_URL = API_VERSION + "/events/{eventId}/room";
        public static final String STAFF_ROOM_URL = API_VERSION + "/staff/events/{eventId}/room";
        public static final String WS_TICKET = "/ws-ticket";
        public static final String MESSAGES = "/messages";
        public static final String UNREAD_COUNT = "/unread-count";
        public static final String READ = "/read";
        public static final String SEEN = "/seen";
    }
}
