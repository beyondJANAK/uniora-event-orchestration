package com.uniora.auth_service.dto.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LogoutReq {
    private String bearerToken;
    private String refreshToken;
}
