package com.uniora.auth_service.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForgotPasswordReq {
    @NotBlank
    private String username;
}
