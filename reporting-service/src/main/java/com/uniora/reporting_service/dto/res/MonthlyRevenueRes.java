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
public class MonthlyRevenueRes {
    private String month;
    private int bookingCount;
    private BigDecimal grossRevenue;
    private BigDecimal platformFees;
    private BigDecimal organizerNet;
}
