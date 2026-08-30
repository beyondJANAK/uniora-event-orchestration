package com.uniora.notification_service.dto.req;

import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.Set;

@Getter
@Setter
public class SendNotificationReq {

    // Required when target is null/SINGLE_USER; ignored for broadcast targets.
    private Long userId;

    // Defaults to SINGLE_USER when null (backward compatible with the single-recipient send).
    private BroadcastTarget target;

    // Required when target == EVENT_STAFF.
    private Long eventId;

    // Either templateName, or at least one of customEmailBody/customInAppBody, is required.
    private NotificationTemplateName templateName;

    @NotEmpty
    private Set<NotificationChannel> channels;

    private Map<String, String> variables;

    private String customEmailSubject;
    private String customEmailBody;
    private String customInAppBody;

    public enum BroadcastTarget {
        SINGLE_USER, ALL_CUSTOMERS, EVENT_STAFF
    }
}
