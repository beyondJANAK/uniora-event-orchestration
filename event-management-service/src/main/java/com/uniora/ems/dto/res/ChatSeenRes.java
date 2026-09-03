package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// seenUpToId is the highest message id that EVERY OTHER active participant (organizer + any
// operationally-valid staff) has read - i.e. group "seen by all", not a per-viewer receipt. 0
// means nobody but the sender has read anything yet.
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatSeenRes {
    private Long eventId;
    private long seenUpToId;
}
