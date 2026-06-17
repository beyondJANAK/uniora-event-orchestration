package com.uniora.notification_service.consumer;

import com.uniora.notification_service.service.NotificationService;
import com.uniora.shared_library.config.rabbitmq.RabbitMQConfig;
import com.uniora.shared_library.dto.event.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void consume(NotificationEvent event) {
        log.info("Received notification event: userId={}, template={}", event.getUserId(), event.getTemplateName());
        try {
            notificationService.processNotificationEvent(event);
        } catch (Exception e) {
            log.error("Failed to process notification event for userId={}: {}", event.getUserId(), e.getMessage(), e);
        }
    }
}
