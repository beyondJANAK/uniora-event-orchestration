package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PublicEventListRes {
    private Long id;
    private String title;
    private String slug;
    private String shortDescription;
    private String eventTypeName;
    private String categoryName;
    private String venueName;
    private String city;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long coverImageId;
    private boolean isFeatured;
    private boolean isFree;
    private BigDecimal minPrice;
    private Long organizerId;
    private String organizerName;
}
