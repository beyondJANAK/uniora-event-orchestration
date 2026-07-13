package com.uniora.ems.dto.res;

import com.uniora.ems.enums.WaitlistStatus;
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
public class WaitlistEntryRes {
    private Long id;
    private Long eventId;
    private String eventTitle;
    private String eventSlug;
    private int position;
    private WaitlistStatus status;
    private LocalDateTime notifiedAt;
    private LocalDateTime createdDate;
}
