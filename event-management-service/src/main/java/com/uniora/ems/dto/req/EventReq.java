package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
public class EventReq {
    private Long id;
    @NotBlank
    private String title;
    private String shortDescription;
    private String description;
    @NotNull
    private Long eventTypeId;
    @NotNull
    private Long categoryId;
    private Long venueId;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @NotNull
    private LocalTime startTime;
    @NotNull
    private LocalTime endTime;
    private String timezone = "Asia/Kathmandu";
    private Integer maxCapacity;
    private Long coverImageId;
    private boolean isFree;
    private boolean isPublic = true;
    private LocalDateTime registrationOpensAt;
    private LocalDateTime registrationClosesAt;
    private String cancellationPolicy;
    private String termsAndConditions;
    private String contactEmail;
    private String contactPhone;
    private String websiteUrl;
    private Long currencyId;
    private List<String> tags;
}
