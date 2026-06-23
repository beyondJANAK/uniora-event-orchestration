package com.uniora.ems.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOtpReq {
    @NotBlank
    @Email
    private String email;
    @NotBlank
    private String otp;
}
