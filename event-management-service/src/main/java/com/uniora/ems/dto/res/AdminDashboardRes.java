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
public class AdminDashboardRes {
    private long totalEvents;
    private long activeEvents;
    private long completedEvents;
    private long totalBookings;
    private long confirmedBookings;
    private BigDecimal totalRevenue;
    private BigDecimal platformFees;
    private BigDecimal pendingPayouts;
    private List<StatusBreakdown> eventsByStatus;
    private List<MonthlyTrend> monthlyTrend;
    private List<TopEvent> topEvents;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StatusBreakdown {
        private String status;
        private long count;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MonthlyTrend {
        private String month;
        private long bookingCount;
        private BigDecimal grossRevenue;
        private BigDecimal platformFees;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopEvent {
        private Long eventId;
        private String eventTitle;
        private long confirmedBookings;
        private BigDecimal grossRevenue;
    }
}
