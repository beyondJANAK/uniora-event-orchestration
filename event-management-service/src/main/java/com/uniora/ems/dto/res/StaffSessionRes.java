package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaffSessionRes {
    private String token;
    private Long staffIdentityId;
    private String fullName;
    private String email;
    private List<StaffAssignmentRes> assignments;
}
