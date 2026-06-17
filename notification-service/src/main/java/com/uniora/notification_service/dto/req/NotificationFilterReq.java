package com.uniora.notification_service.dto.req;

import com.uniora.shared_library.dto.req.SearchFilter;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationFilterReq extends SearchFilter {
    private String status;
    private String type;
}
