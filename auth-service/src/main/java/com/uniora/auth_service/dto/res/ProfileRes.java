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
public class ProfileRes {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phoneNumber;
    private Long profileImageId;
}
