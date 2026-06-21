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
public class TicketBreakdownRes {
    private String ticketTypeName;
    private String category;
    private BigDecimal price;
    private int sold;
    private int total;
    private BigDecimal revenue;
}
