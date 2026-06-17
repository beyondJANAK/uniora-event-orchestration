package com.uniora.notification_service.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailPreviewReq {
    @NotBlank
    private String body;
}
