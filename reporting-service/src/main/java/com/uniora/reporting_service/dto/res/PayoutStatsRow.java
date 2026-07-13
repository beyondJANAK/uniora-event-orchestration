package com.uniora.reporting_service.dto.res;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PayoutStatsRow {
    private Long totalPayouts;
    private BigDecimal totalOrganizerPayouts;
}
