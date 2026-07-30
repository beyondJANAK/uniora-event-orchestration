package com.uniora.ems.dto.res;

import com.uniora.ems.enums.ChatSenderType;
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
public class ChatMessageRes {
    private Long id;
    private Long eventId;
    private ChatSenderType senderType;
    private Long senderRefId;
    private String senderName;
    private String content;
    private LocalDateTime createdDate;
}
