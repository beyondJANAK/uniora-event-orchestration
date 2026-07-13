package com.uniora.reporting_service.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlatformOverviewRes {
    private long totalEvents;
    private long publishedEvents;
    private long completedEvents;
    private long totalBookings;
    private long confirmedBookings;
    private long cancelledBookings;
    private long refundedBookings;
    private BigDecimal totalGrossRevenue;
    private BigDecimal totalPlatformFees;
    private BigDecimal totalOrganizerPayouts;
    private BigDecimal pendingOrganizerEarnings;
    private long totalPayouts;
}
