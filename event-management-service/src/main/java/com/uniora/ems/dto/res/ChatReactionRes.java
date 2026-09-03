package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// One emoji's aggregate on a message. reactorKeys is "TYPE:refId" per reactor (matches the
// frontend's own participantKey() format) so the client can locally derive "did I react?"
// without the server needing to know which participant is asking.
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatReactionRes {
    private String emoji;
    private int count;
    private List<String> reactorKeys;
}
