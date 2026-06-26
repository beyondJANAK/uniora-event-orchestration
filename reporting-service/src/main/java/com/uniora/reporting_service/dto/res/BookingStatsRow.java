package com.uniora.reporting_service.dto.res;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BookingStatsRow {
    private Long totalBookings;
    private Long confirmedBookings;
    private Long cancelledBookings;
    private Long refundedBookings;
    private BigDecimal totalGrossRevenue;
    private BigDecimal totalPlatformFees;
    private BigDecimal pendingOrganizerEarnings;
}
