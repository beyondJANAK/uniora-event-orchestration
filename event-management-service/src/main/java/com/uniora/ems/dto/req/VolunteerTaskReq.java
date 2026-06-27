package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class VolunteerTaskReq {
    @NotBlank(message = "Title is required")
    private String title;
    private String description;
    private LocalDateTime dueAt;
    private Long assignedToStaffId;
}
