package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EventRes {
    private Long id;
    private String title;
    private String slug;
    private String shortDescription;
    private String description;
    private Long eventTypeId;
    private String eventTypeName;
    private Long categoryId;
    private String categoryName;
    private Long venueId;
    private String venueName;
    private Long organizerId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String timezone;
    private String status;
    private Integer maxCapacity;
    private int totalBooked;
    private int totalCheckedIn;
    private Long coverImageId;
    private boolean isFeatured;
    private boolean isFree;
    private boolean isPublic;
    private LocalDateTime registrationOpensAt;
    private LocalDateTime registrationClosesAt;
    private String cancellationPolicy;
    private String termsAndConditions;
    private String contactEmail;
    private String contactPhone;
    private String websiteUrl;
    private Long currencyId;
    private String currencyCode;
    private String cancellationReason;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private boolean isActive;
    private List<String> tags;
    private LocalDateTime createdDate;
}
