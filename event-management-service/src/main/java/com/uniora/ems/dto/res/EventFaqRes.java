package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EventFaqRes {
    private Long id;
    private Long eventId;
    private String question;
    private String answer;
    private int displayOrder;
    private boolean isActive;
}
