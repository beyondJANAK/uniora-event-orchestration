package com.uniora.ems.dto.req;

import lombok.Getter;
import lombok.Setter;

// Cursor pagination, not offset-based - doesn't fit SearchFilter/PaginationRequest, which are
// offset/page based. beforeMessageId null => latest page; otherwise => the page just before it.
@Getter
@Setter
public class ChatHistoryReq {
    private Long beforeMessageId;
    private Integer size = 30;
}
