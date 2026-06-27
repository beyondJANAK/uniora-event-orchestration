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
public class VolunteerTaskRes {
    private Long id;
    private Long eventId;
    private String eventTitle;
    private String title;
    private String description;
    private LocalDateTime dueAt;
    private Long assignedToStaffId;
    private String assignedToName;
    private String status;
    private LocalDateTime completedAt;
    private LocalDateTime createdDate;
}
