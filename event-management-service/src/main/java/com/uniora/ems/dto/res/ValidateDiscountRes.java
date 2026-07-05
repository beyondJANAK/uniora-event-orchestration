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
public class ValidateDiscountRes {
    private String code;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String description;
}
