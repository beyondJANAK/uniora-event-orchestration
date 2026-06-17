package com.uniora.notification_service.dto.req;

import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.Set;

@Getter
@Setter
public class SendNotificationReq {

    @NotNull
    private Long userId;

    // Either templateName, or at least one of customEmailBody/customInAppBody, is required.
    private NotificationTemplateName templateName;

    @NotEmpty
    private Set<NotificationChannel> channels;

    private Map<String, String> variables;

    private String customEmailSubject;
    private String customEmailBody;
    private String customInAppBody;
}
