package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaffIdentityRes {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private LocalDateTime createdDate;
    private int totalAssignments;
    private List<EventStaffRes> history;
}
