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
public class OrganizerVerificationRes {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String verificationStatus;
    private Long verificationDocumentId;
    private String verificationNote;
    private LocalDateTime createdDate;
    private LocalDateTime verifiedDate;
    private String verifiedBy;
    private Long verifiedById;
}