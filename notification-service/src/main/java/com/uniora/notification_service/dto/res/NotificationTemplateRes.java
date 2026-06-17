package com.uniora.notification_service.dto.res;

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
public class NotificationTemplateRes {
    private Long id;
    private String name;
    private String emailSubject;
    private String emailBody;
    private String inAppBody;
    private String variables;
    private String description;
    private boolean active;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
}
