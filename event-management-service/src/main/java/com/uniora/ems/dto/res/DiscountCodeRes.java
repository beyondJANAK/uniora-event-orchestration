package com.uniora.ems.dto.res;

import com.uniora.ems.enums.DiscountCodeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DiscountCodeRes {
    private Long id;
    private String code;
    private Long eventId;
    private String eventTitle;
    private DiscountCodeType type;
    private BigDecimal value;
    private Integer maxUses;
    private int usedCount;
    private LocalDate validFrom;
    private LocalDate validTo;
    private boolean active;
    private LocalDateTime createdDate;
}
