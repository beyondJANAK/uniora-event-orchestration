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
public class NotificationLogRes {
    private Long id;
    private Long userId;
    private String templateName;
    private String type;
    private String status;
    private String subject;
    private String body;
    private LocalDateTime readAt;
    private String errorMessage;
    private LocalDateTime createdDate;
}
