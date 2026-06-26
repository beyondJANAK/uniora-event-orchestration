package com.uniora.ems.dto.res;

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
public class OrganizerRevenueSummaryRes {
    private BigDecimal grossRevenue;
    private BigDecimal totalPlatformFee;
    private BigDecimal netEarnings;
    private BigDecimal pendingPayoutAmount;
    private BigDecimal paidOutAmount;
    private int confirmedBookingCount;
}
