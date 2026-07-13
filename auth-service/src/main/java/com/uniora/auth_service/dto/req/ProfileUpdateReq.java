package com.uniora.auth_service.dto.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileUpdateReq {
    private String fullName;
    private String phoneNumber;
    private Long profileImageId;
}
