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
public class CategoryBreakdownRes {
    private String categoryName;
    private long eventCount;
    private long bookingCount;
    private BigDecimal revenue;
}
