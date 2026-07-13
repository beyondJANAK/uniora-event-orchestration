package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketSummaryRes {
    private int totalCapacity;
    private int totalSold;
    private int totalReserved;
    private int totalAvailable;
    private List<TicketTypeRes> breakdown;
}
