package com.uniora.reporting_service.service;

import com.uniora.reporting_service.dto.req.ReportFilterReq;
import com.uniora.reporting_service.dto.res.BookingReportRow;
import com.uniora.reporting_service.dto.res.BookingStatsRow;
import com.uniora.reporting_service.dto.res.BookingStatusBreakdownRes;
import com.uniora.reporting_service.dto.res.CategoryBreakdownRes;
import com.uniora.reporting_service.dto.res.EventReportRow;
import com.uniora.reporting_service.dto.res.EventStatsRow;
import com.uniora.reporting_service.dto.res.MonthlyRevenueRes;
import com.uniora.reporting_service.dto.res.PayoutReportRow;
import com.uniora.reporting_service.dto.res.PayoutStatsRow;
import com.uniora.reporting_service.dto.res.PlatformOverviewRes;
import com.uniora.reporting_service.dto.res.RevenueReportRow;
import com.uniora.reporting_service.dto.res.TopEventRes;
import com.uniora.reporting_service.mapper.ReportMapper;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    public PlatformOverviewRes getOverview(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);

        EventStatsRow events = reportMapper.getEventStats();
        BookingStatsRow bookings = reportMapper.getBookingStats();
        PayoutStatsRow payouts = reportMapper.getPayoutStats();

        return PlatformOverviewRes.builder()
                .totalEvents(events.getTotalEvents())
                .publishedEvents(events.getPublishedEvents())
                .completedEvents(events.getCompletedEvents())
                .totalBookings(bookings.getTotalBookings())
                .confirmedBookings(bookings.getConfirmedBookings())
                .cancelledBookings(bookings.getCancelledBookings())
                .refundedBookings(bookings.getRefundedBookings())
                .totalGrossRevenue(bookings.getTotalGrossRevenue())
                .totalPlatformFees(bookings.getTotalPlatformFees())
                .pendingOrganizerEarnings(bookings.getPendingOrganizerEarnings())
                .totalPayouts(payouts.getTotalPayouts())
                .totalOrganizerPayouts(payouts.getTotalOrganizerPayouts())
                .build();
    }

    public List<MonthlyRevenueRes> getRevenueTrend(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return reportMapper.getRevenueTrend();
    }

    public List<TopEventRes> getTopEvents(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return reportMapper.getTopEvents();
    }

    public List<CategoryBreakdownRes> getCategoryBreakdown(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return reportMapper.getCategoryBreakdown();
    }

    public List<BookingStatusBreakdownRes> getBookingStatusBreakdown(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return reportMapper.getBookingStatusBreakdown();
    }

    public List<EventReportRow> getEventsReport(ReportFilterReq filter, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = resolveOrganizerId();
        String search = filter.getSearchValue() != null ? filter.getSearchValue() : "";
        return reportMapper.getEventsReport(organizerId, search, filter.getStatus());
    }

    public List<BookingReportRow> getBookingsReport(ReportFilterReq filter, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = resolveOrganizerId();
        String search = filter.getSearchValue() != null ? filter.getSearchValue() : "";
        return reportMapper.getBookingsReport(organizerId, search, filter.getStatus());
    }

    public List<RevenueReportRow> getRevenueReport(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = resolveOrganizerId();
        return reportMapper.getRevenueReport(organizerId);
    }

    public List<PayoutReportRow> getPayoutsReport(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = resolveOrganizerId();
        return reportMapper.getPayoutsReport(organizerId);
    }

    private Long resolveOrganizerId() {
        if ("EVENT_ORGANIZER".equals(authenticatedUser.getUserType())) {
            return authenticatedUser.getId();
        }
        return null;
    }
}
