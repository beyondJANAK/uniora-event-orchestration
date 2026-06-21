package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaffAccessInfoRes {
    private Long staffId;
    private String eventTitle;
    private LocalDate eventStartDate;
    private LocalDate eventEndDate;
    private String venueName;
    private String eventRole;
    private String fullName;
    private String status;
    private boolean expired;
}
