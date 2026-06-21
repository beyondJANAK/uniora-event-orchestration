package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class EventScheduleReq {
    private Long id;
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private LocalDate sessionDate;
    @NotNull
    private LocalTime startTime;
    @NotNull
    private LocalTime endTime;
    private String locationDetail;
    private String speakerName;
    private String speakerTitle;
    private Long speakerImageId;
    private Integer displayOrder;
}
