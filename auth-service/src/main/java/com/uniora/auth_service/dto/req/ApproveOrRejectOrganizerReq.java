package com.uniora.auth_service.dto.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveOrRejectOrganizerReq {
    private Long id;
    private boolean isApproved;
}
