package com.uniora.ems.service;

import com.uniora.ems.dto.res.AdminDashboardRes;
import com.uniora.ems.dto.res.OrganizerDashboardRes;
import com.uniora.ems.mapper.DashboardMapper;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrganizerDashboardService {

    private final DashboardMapper dashboardMapper;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    public OrganizerDashboardRes getDashboard(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = authenticatedUser.getId();
        DashboardMapper.EventCountRow events = dashboardMapper.getEventCounts(organizerId);
        DashboardMapper.BookingCountRow bookings = dashboardMapper.getBookingCounts(organizerId);
        return OrganizerDashboardRes.builder()
                .totalEvents(events.getTotalEvents())
                .activeEvents(events.getActiveEvents())
                .completedEvents(events.getCompletedEvents())
                .totalBookings(bookings.getTotalBookings())
                .confirmedBookings(bookings.getConfirmedBookings())
                .grossRevenue(bookings.getGrossRevenue())
                .platformFees(bookings.getPlatformFees())
                .netRevenue(bookings.getNetRevenue())
                .pendingPayout(bookings.getPendingPayout())
                .eventsByStatus(dashboardMapper.getEventsByStatus(organizerId))
                .monthlyTrend(dashboardMapper.getMonthlyTrend(organizerId))
                .topEvents(dashboardMapper.getTopEvents(organizerId))
                .build();
    }
}
