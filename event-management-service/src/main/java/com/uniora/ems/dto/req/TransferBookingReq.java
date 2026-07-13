package com.uniora.ems.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransferBookingReq {
    @NotBlank
    private String newName;

    @NotBlank
    @Email
    private String newEmail;

    private String newPhone;
}
