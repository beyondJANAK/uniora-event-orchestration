package com.uniora.ems.service;

import com.uniora.ems.dto.res.AdminDashboardRes;
import com.uniora.ems.mapper.DashboardMapper;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final DashboardMapper dashboardMapper;
    private final String className = this.getClass().getName();

    public AdminDashboardRes getDashboard(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        DashboardMapper.EventCountRow events = dashboardMapper.getEventCounts(null);
        DashboardMapper.BookingCountRow bookings = dashboardMapper.getBookingCounts(null);
        return AdminDashboardRes.builder()
                .totalEvents(events.getTotalEvents())
                .activeEvents(events.getActiveEvents())
                .completedEvents(events.getCompletedEvents())
                .totalBookings(bookings.getTotalBookings())
                .confirmedBookings(bookings.getConfirmedBookings())
                .totalRevenue(bookings.getGrossRevenue())
                .platformFees(bookings.getPlatformFees())
                .pendingPayouts(bookings.getPendingPayout())
                .eventsByStatus(dashboardMapper.getEventsByStatus(null))
                .monthlyTrend(dashboardMapper.getMonthlyTrend(null))
                .topEvents(dashboardMapper.getTopEvents(null))
                .build();
    }
}
