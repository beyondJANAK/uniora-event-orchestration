package com.uniora.ems.dto.req;

import com.uniora.ems.enums.DiscountCodeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateDiscountCodeReq {
    @NotBlank
    private String code;
    private Long eventId;
    @NotNull
    private DiscountCodeType type;
    @NotNull
    @Positive
    private BigDecimal value;
    private Integer maxUses;
    private LocalDate validFrom;
    private LocalDate validTo;
}
