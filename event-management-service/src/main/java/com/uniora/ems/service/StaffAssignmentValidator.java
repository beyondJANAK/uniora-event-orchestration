package com.uniora.ems.service;

import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.enums.EventRole;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.enums.StaffStatus;

import java.time.LocalDateTime;

/**
 * Pure functions for the operational validity window of an event staff assignment.
 * GATE_KEEPER is always bound to the event's own start/end. VOLUNTEER is the only role with
 * a customizable window (e.g. starting before the event for setup duties).
 */
public final class StaffAssignmentValidator {

    private StaffAssignmentValidator() {}

    public static LocalDateTime effectiveStart(EventStaff assignment, Event event) {
        if (assignment.getEventRole() == EventRole.GATE_KEEPER || assignment.getAssignmentStartAt() == null) {
            return LocalDateTime.of(event.getStartDate(), event.getStartTime());
        }
        return assignment.getAssignmentStartAt();
    }

    public static LocalDateTime effectiveEnd(EventStaff assignment, Event event) {
        if (assignment.getEventRole() == EventRole.GATE_KEEPER || assignment.getAssignmentEndAt() == null) {
            return LocalDateTime.of(event.getEndDate(), event.getEndTime());
        }
        return assignment.getAssignmentEndAt();
    }

    public static boolean isLoginEligible(EventStaff assignment) {
        return assignment.getStatus() == StaffStatus.ACCEPTED || assignment.getStatus() == StaffStatus.ACTIVE;
    }

    public static boolean isOperationallyValid(EventStaff assignment, Event event, LocalDateTime now) {
        if (!isLoginEligible(assignment) || event.getStatus() == EventStatus.CANCELLED) {
            return false;
        }
        LocalDateTime start = effectiveStart(assignment, event);
        LocalDateTime end = effectiveEnd(assignment, event);
        return !now.isBefore(start) && !now.isAfter(end);
    }
}
