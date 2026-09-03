package com.uniora.ems.dto.res;

import com.uniora.ems.enums.ChatSenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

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

    private Long replyToId;
    private String replyToSenderName;
    private String replyToContent;

    private Long attachmentId;
    private String attachmentName;
    private String attachmentType;
    private Long attachmentSize;

    private boolean edited;
    private boolean deleted;

    private List<ChatReactionRes> reactions;
}
