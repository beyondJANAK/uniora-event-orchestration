package com.uniora.reporting_service.dto.res;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventStatsRow {
    private Long totalEvents;
    private Long publishedEvents;
    private Long completedEvents;
}
