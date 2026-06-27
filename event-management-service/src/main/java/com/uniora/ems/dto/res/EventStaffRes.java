package com.uniora.ems.dto.res;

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
public class EventStaffRes {
    private Long id;
    private Long eventId;
    private Long staffIdentityId;
    private String fullName;
    private String email;
    private String phone;
    private String eventRole;
    private String assignmentNote;
    private String status;
    private LocalDateTime assignmentStartAt;
    private LocalDateTime assignmentEndAt;
    private LocalDateTime assignedDate;
    private LocalDateTime respondedAt;
    private LocalDateTime removedAt;
    private String removalReason;
    private boolean isActive;
    private boolean canScanTickets;
}
