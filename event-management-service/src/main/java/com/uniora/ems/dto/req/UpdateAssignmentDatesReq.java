package com.uniora.ems.dto.req;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UpdateAssignmentDatesReq {
    private LocalDateTime assignmentStartAt;
    private LocalDateTime assignmentEndAt;
}
