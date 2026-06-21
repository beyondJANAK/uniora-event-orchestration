package com.uniora.shared_library.dto.event;

import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationEvent {
    private Long userId;
    // Used instead of userId when the recipient has no auth-service account (e.g. event staff with no login).
    private String recipientEmail;
    private String recipientName;
    private NotificationTemplateName templateName;
    private Set<NotificationChannel> channels;
    private Map<String, String> variables;
    private String customEmailSubject;
    private String customEmailBody;
    private String customInAppBody;
}
