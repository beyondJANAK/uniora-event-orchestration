package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketTypeRes {
    private Long id;
    private Long eventId;
    private String name;
    private String description;
    private Long ticketCategoryId;
    private String ticketCategoryName;
    private BigDecimal price;
    private Long currencyId;
    private String currencyCode;
    private int totalQuantity;
    private int soldQuantity;
    private int reservedQuantity;
    private int availableQuantity;
    private boolean isSoldOut;
    private Long seatTypeId;
    private String seatTypeName;
    private String sectionName;
    private LocalDateTime saleStartDate;
    private LocalDateTime saleEndDate;
    private int minPerOrder;
    private int maxPerOrder;
    private int displayOrder;
    private boolean isActive;
}
