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
public class StaffAssignmentRes {
    private Long eventStaffId;
    private Long eventId;
    private String eventTitle;
    private String eventRole;
    private String status;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private boolean currentlyValid;
    private boolean canScanTickets;
}
