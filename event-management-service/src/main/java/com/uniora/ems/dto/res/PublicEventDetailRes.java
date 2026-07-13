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
public class PublicEventDetailRes {
    private Long id;
    private String title;
    private String slug;
    private String shortDescription;
    private String description;
    private String eventTypeName;
    private String categoryName;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String timezone;
    private String status;
    private Long coverImageId;
    private boolean isFeatured;
    private boolean isFree;
    private LocalDateTime registrationOpensAt;
    private LocalDateTime registrationClosesAt;
    private String cancellationPolicy;
    private String termsAndConditions;
    private String contactEmail;
    private String contactPhone;
    private String websiteUrl;
    private String currencyCode;
    private List<String> tags;
    private VenueRes venue;
    private List<TicketTypeRes> tickets;
    private List<EventScheduleRes> schedule;
    private List<EventFaqRes> faqs;
    private List<EventImageRes> images;
}
