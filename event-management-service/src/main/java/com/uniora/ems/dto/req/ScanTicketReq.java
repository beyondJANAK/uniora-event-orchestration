package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScanTicketReq {
    @NotBlank(message = "Booking number is required")
    private String bookingNumber;
}
