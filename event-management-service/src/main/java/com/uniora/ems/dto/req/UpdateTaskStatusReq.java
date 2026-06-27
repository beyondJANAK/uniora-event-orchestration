package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTaskStatusReq {
    @NotBlank(message = "Status is required")
    private String status;
}
