package com.uniora.notification_service.dto.req;

import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationTemplateReq {

    private Long id;

    @NotNull
    private NotificationTemplateName name;

    private String emailSubject;

    private String emailBody;

    private String inAppBody;

    private String variables;

    private String description;
}
