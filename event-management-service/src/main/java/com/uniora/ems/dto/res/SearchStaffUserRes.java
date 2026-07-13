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
public class SearchStaffUserRes {
    private boolean found;
    private Long staffIdentityId;
    private String fullName;
    private String email;
    private String phone;
    private List<StaffConflictRes> conflicts;
}
