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
public class EventAnalyticsSummaryRes {
    private int totalCapacity;
    private int totalBooked;
    private int totalCheckedIn;
    private BigDecimal totalRevenue;
    private int staffCount;
    private List<TicketBreakdownRes> ticketBreakdown;
    private StatusBreakdownRes statusBreakdown;
}
