package com.uniora.auth_service.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserRes {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phoneNumber;
    private String userType;
    private String role;
    private String status;
    private boolean emailVerified;
    private LocalDateTime createdDate;
}
