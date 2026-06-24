package com.uniora.auth_service.dto.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ToggleOrganizerApprovalReq {
    private Long id;
    private Boolean isApproved;
    private String note;
}
