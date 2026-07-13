package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveEventReq {
    @NotBlank(message = "Rejection reason is required")
    private String reason;
}
