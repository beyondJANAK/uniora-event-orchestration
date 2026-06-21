package com.uniora.ems.service;

import com.uniora.ems.dto.res.CheckinStatsRes;
import com.uniora.ems.dto.res.EventAnalyticsSummaryRes;
import com.uniora.ems.dto.res.SalesTrendPointRes;
import com.uniora.ems.dto.res.StatusBreakdownRes;
import com.uniora.ems.dto.res.TicketBreakdownRes;
import com.uniora.ems.dto.res.TicketTypeCheckinRes;
import com.uniora.ems.dto.res.TicketTypeRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.enums.EventRole;
import com.uniora.ems.enums.StaffStatus;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventStaffRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventAnalyticsService {

    private final EventRepository eventRepository;
    private final EventStaffRepository eventStaffRepository;
    private final TicketTypeService ticketTypeService;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    public EventAnalyticsSummaryRes getSummary(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertCanView(event);

        List<TicketTypeRes> ticketTypes = ticketTypeService.listTicketTypes(eventId, urn);
        List<TicketBreakdownRes> breakdown = ticketTypes.stream()
                .map(t -> TicketBreakdownRes.builder()
                        .ticketTypeName(t.getName())
                        .category(t.getTicketCategoryName())
                        .price(t.getPrice())
                        .sold(t.getSoldQuantity())
                        .total(t.getTotalQuantity())
                        .revenue(t.getPrice().multiply(BigDecimal.valueOf(t.getSoldQuantity())))
                        .build())
                .toList();

        int totalCapacity = ticketTypes.stream().mapToInt(TicketTypeRes::getTotalQuantity).sum();
        BigDecimal totalRevenue = breakdown.stream().map(TicketBreakdownRes::getRevenue).reduce(BigDecimal.ZERO, BigDecimal::add);
        int staffCount = (int) eventStaffRepository.findByEventId(eventId).stream().filter(s -> s.isActive() && s.getStatus() != StaffStatus.REMOVED).count();

        return EventAnalyticsSummaryRes.builder()
                .totalCapacity(totalCapacity)
                .totalBooked(event.getTotalBooked())
                .totalCheckedIn(event.getTotalCheckedIn())
                .totalRevenue(totalRevenue)
                .staffCount(staffCount)
                .ticketBreakdown(breakdown)
                .statusBreakdown(StatusBreakdownRes.builder()
                        .confirmed(event.getTotalBooked())
                        .cancelled(0)
                        .checkedIn(event.getTotalCheckedIn())
                        .build())
                .build();
    }

    public List<SalesTrendPointRes> getSalesTrend(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertCanView(event);
        // Per-day sales records live in booking-management-service (not in this service's schema);
        // this service can only report aggregate sold/revenue counters, not a daily breakdown.
        return List.of();
    }

    public CheckinStatsRes getCheckinStats(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertCanView(event);

        List<TicketTypeRes> ticketTypes = ticketTypeService.listTicketTypes(eventId, urn);
        double checkinRate = event.getTotalBooked() > 0 ? (double) event.getTotalCheckedIn() / event.getTotalBooked() : 0.0;
        // Per-ticket-type check-in counts and peak check-in hour require check-in timestamps,
        // which this service does not record; only the event-level total is available.
        List<TicketTypeCheckinRes> byType = ticketTypes.stream()
                .map(t -> TicketTypeCheckinRes.builder().name(t.getName()).checkedIn(0).total(t.getSoldQuantity()).build())
                .toList();

        return CheckinStatsRes.builder()
                .checkinRate(checkinRate)
                .peakHour(null)
                .byTicketType(byType)
                .build();
    }

    private void assertCanView(Event event) {
        if (event.getOrganizerId().equals(authenticatedUser.getId())) {
            return;
        }
        boolean isActiveManager = eventStaffRepository.findByEventId(event.getId()).stream()
                .anyMatch(s -> s.getEventRole() == EventRole.EVENT_MANAGER
                        && s.getStatus() == StaffStatus.ACTIVE
                        && s.getUserId() != null
                        && s.getUserId().equals(authenticatedUser.getId()));
        if (!isActiveManager) {
            throw new AccessDeniedException("You do not have access to this event's analytics");
        }
    }
}
