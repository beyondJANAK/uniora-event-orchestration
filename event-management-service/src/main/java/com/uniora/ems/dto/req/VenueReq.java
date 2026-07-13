package com.uniora.ems.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class VenueReq {
    private Long id;
    @NotBlank
    private String name;
    private String description;
    @NotBlank
    private String addressLine1;
    private String addressLine2;
    @NotBlank
    private String city;
    private String state;
    @NotBlank
    private String country;
    private String postalCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer totalCapacity;
    @NotNull
    private Long venueTypeId;
    private String contactPhone;
    @Email
    private String contactEmail;
    private String websiteUrl;
    private Long coverImageId;
    private Long mapImageId;
}
