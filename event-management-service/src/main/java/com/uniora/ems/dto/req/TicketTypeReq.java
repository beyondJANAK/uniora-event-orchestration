package com.uniora.ems.dto.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TicketTypeReq {
    private Long id;
    @NotBlank
    private String name;
    private String description;
    @NotNull
    private Long ticketCategoryId;
    @NotNull
    @PositiveOrZero
    private BigDecimal price;
    private Long currencyId;
    @NotNull
    @Min(1)
    private Integer totalQuantity;
    private Long seatTypeId;
    private String sectionName;
    private LocalDateTime saleStartDate;
    private LocalDateTime saleEndDate;
    private Integer minPerOrder;
    private Integer maxPerOrder;
    private Integer displayOrder;
}
