package com.uniora.auth_service.dto.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeRoleReq {
    private Long userId;
    private String roleCode;
}
