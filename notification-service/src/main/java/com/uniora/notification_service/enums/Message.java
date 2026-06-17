package com.uniora.notification_service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Message {
    TEMPLATE_SAVED("template.saved"),
    TEMPLATE_UPDATED("template.updated"),
    TEMPLATE_TOGGLED("template.toggled"),
    TEMPLATE_DELETED("template.deleted"),
    NOTIFICATION_SENT("notification.sent"),
    NOTIFICATION_READ("notification.read"),
    NOTIFICATIONS_READ_ALL("notifications.read.all");

    final String code;
}
