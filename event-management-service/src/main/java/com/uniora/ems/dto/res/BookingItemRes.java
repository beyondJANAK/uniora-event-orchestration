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
public class BookingItemRes {
    private Long id;
    private Long ticketTypeId;
    private String ticketTypeNameSnapshot;
    private BigDecimal unitPrice;
    private int quantity;
    private BigDecimal subtotal;
}
