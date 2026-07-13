package com.uniora.ems.dto.req;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateBookingReq {
    @NotNull
    private Long eventId;

    @NotEmpty
    @Valid
    private List<BookingItemReq> items;

    @NotBlank
    private String contactName;

    @NotBlank
    @Email
    private String contactEmail;

    private String contactPhone;

    private String promoCode;
}
