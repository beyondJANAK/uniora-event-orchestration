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
public class EventImageRes {
    private Long id;
    private Long eventId;
    private Long storedObjectId;
    private String imageType;
    private int displayOrder;
    private String caption;
    private boolean isActive;
}
