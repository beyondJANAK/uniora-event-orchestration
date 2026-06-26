package com.uniora.ems.dto.req;

import com.uniora.shared_library.dto.req.SearchFilter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class EventSearchReq extends SearchFilter {
    private Long categoryId;
    private Long eventTypeId;
    private String city;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Boolean isFree;
    private Boolean isFeatured;
    private String sortBy;
    private Long organizerId;

    public String getCity() {
        return city != null ? city : "";
    }
}
