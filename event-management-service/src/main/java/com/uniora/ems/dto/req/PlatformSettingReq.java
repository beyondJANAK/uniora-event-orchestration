package com.uniora.ems.dto.req;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PlatformSettingReq {
    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private BigDecimal commissionPercentage;
}
