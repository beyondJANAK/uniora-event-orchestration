package com.uniora.notification_service.dto.res;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoRes {
    private Long id;
    private String email;
    private String fullName;
    private String username;
}
