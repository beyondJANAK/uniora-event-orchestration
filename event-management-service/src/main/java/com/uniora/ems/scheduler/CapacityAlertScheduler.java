package com.uniora.ems.scheduler;

import com.uniora.ems.entity.Event;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.repo.EventRepository;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.messaging.NotificationPublisher;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CapacityAlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(CapacityAlertScheduler.class);

    private final EventRepository eventRepository;
    private final NotificationPublisher notificationPublisher;

    // Run every 15 minutes
    @Scheduled(fixedRate = 15 * 60 * 1000)
    @Transactional
    public void checkCapacity() {
        eventRepository.findAll().stream()
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED || e.getStatus() == EventStatus.ONGOING)
                .filter(e -> e.getMaxCapacity() != null && e.getMaxCapacity() > 0)
                .forEach(this::processEvent);
    }

    private void processEvent(Event event) {
        int capacity = event.getMaxCapacity();
        int booked = event.getTotalBooked();
        double pct = (double) booked / capacity * 100;

        if (!event.isAlert80Sent() && pct >= 80) {
            sendAlert(event, NotificationTemplateName.CAPACITY_ALERT_80,
                    "80% capacity reached", booked, capacity);
            event.setAlert80Sent(true);
            if (!event.isAlert50Sent()) event.setAlert50Sent(true);
            eventRepository.save(event);
        } else if (!event.isAlert50Sent() && pct >= 50) {
            sendAlert(event, NotificationTemplateName.CAPACITY_ALERT_50,
                    "50% capacity reached", booked, capacity);
            event.setAlert50Sent(true);
            eventRepository.save(event);
        }
    }

    private void sendAlert(Event event, NotificationTemplateName template,
                           String subject, int booked, int capacity) {
        notificationPublisher.publish(NotificationEvent.builder()
                .userId(event.getOrganizerId())
                .templateName(template)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "eventTitle", event.getTitle(),
                        "bookedCount", String.valueOf(booked),
                        "maxCapacity", String.valueOf(capacity)))
                .build());
        log.info("Sent capacity alert {} for event {}", template.name(), event.getTitle());
    }
}
