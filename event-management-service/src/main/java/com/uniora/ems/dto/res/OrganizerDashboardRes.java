package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrganizerDashboardRes {
    private long totalEvents;
    private long activeEvents;
    private long completedEvents;
    private long totalBookings;
    private long confirmedBookings;
    private BigDecimal grossRevenue;
    private BigDecimal platformFees;
    private BigDecimal netRevenue;
    private BigDecimal pendingPayout;
    private List<AdminDashboardRes.StatusBreakdown> eventsByStatus;
    private List<AdminDashboardRes.MonthlyTrend> monthlyTrend;
    private List<AdminDashboardRes.TopEvent> topEvents;
}
