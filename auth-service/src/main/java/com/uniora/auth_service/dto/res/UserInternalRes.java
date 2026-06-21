package com.uniora.auth_service.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserInternalRes {
    private Long id;
    private String email;
    private String fullName;
    private String username;
    private String phoneNumber;
    private String userType;
    private String verificationStatus;
    private boolean active;
}
