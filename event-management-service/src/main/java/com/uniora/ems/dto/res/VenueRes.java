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
public class VenueRes {
    private Long id;
    private String name;
    private String description;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer totalCapacity;
    private Long venueTypeId;
    private String venueTypeName;
    private String contactPhone;
    private String contactEmail;
    private String websiteUrl;
    private Long coverImageId;
    private Long mapImageId;
    private Long organizerId;
    private boolean isActive;
    private LocalDateTime createdDate;
}
