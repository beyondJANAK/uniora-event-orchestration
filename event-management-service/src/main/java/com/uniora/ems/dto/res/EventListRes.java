package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EventListRes {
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
    private String status;
    private Long coverImageId;
    private boolean isFeatured;
    private boolean isFree;
    private int totalBooked;
    private Integer maxCapacity;
    private LocalDateTime createdDate;
}
