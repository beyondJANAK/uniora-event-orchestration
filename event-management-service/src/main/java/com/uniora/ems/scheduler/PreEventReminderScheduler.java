package com.uniora.ems.scheduler;

import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Event;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.repo.BookingRepository;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class PreEventReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(PreEventReminderScheduler.class);

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final NotificationPublisher notificationPublisher;

    // Run every 30 minutes
    @Scheduled(fixedRate = 30 * 60 * 1000)
    @Transactional
    public void sendReminders() {
        LocalDateTime now = LocalDateTime.now();
        send24hReminders(now);
        send1hReminders(now);
    }

    private void send24hReminders(LocalDateTime now) {
        // Window: events starting between 23h and 25h from now
        LocalDateTime windowStart = now.plusHours(23);
        LocalDateTime windowEnd = now.plusHours(25);
        List<Event> upcomingEvents = eventRepository.findAll().stream()
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED || e.getStatus() == EventStatus.ONGOING)
                .filter(e -> {
                    LocalDateTime start = LocalDateTime.of(e.getStartDate(), e.getStartTime());
                    return !start.isBefore(windowStart) && !start.isAfter(windowEnd);
                })
                .toList();
        if (upcomingEvents.isEmpty()) return;
        List<Long> eventIds = upcomingEvents.stream().map(Event::getId).toList();
        List<Booking> bookings = bookingRepository
                .findByEventIdInAndStatusAndReminder24hSentFalse(eventIds, BookingStatus.CONFIRMED);
        for (Booking booking : bookings) {
            Event event = upcomingEvents.stream()
                    .filter(e -> e.getId().equals(booking.getEventId())).findFirst().orElse(null);
            if (event == null) continue;
            notificationPublisher.publish(NotificationEvent.builder()
                    .recipientEmail(booking.getContactEmail())
                    .recipientName(booking.getContactName())
                    .templateName(NotificationTemplateName.PRE_EVENT_REMINDER_24H)
                    .channels(Set.of(NotificationChannel.EMAIL))
                    .variables(Map.of(
                            "userName", booking.getContactName(),
                            "eventTitle", event.getTitle(),
                            "bookingNumber", booking.getBookingNumber()))
                    .build());
            booking.setReminder24hSent(true);
            bookingRepository.save(booking);
            log.info("Sent 24h reminder for booking {} event {}", booking.getBookingNumber(), event.getTitle());
        }
    }

    private void send1hReminders(LocalDateTime now) {
        // Window: events starting between 50min and 70min from now
        LocalDateTime windowStart = now.plusMinutes(50);
        LocalDateTime windowEnd = now.plusMinutes(70);
        List<Event> upcomingEvents = eventRepository.findAll().stream()
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED || e.getStatus() == EventStatus.ONGOING)
                .filter(e -> {
                    LocalDateTime start = LocalDateTime.of(e.getStartDate(), e.getStartTime());
                    return !start.isBefore(windowStart) && !start.isAfter(windowEnd);
                })
                .toList();
        if (upcomingEvents.isEmpty()) return;
        List<Long> eventIds = upcomingEvents.stream().map(Event::getId).toList();
        List<Booking> bookings = bookingRepository
                .findByEventIdInAndStatusAndReminder1hSentFalse(eventIds, BookingStatus.CONFIRMED);
        for (Booking booking : bookings) {
            Event event = upcomingEvents.stream()
                    .filter(e -> e.getId().equals(booking.getEventId())).findFirst().orElse(null);
            if (event == null) continue;
            notificationPublisher.publish(NotificationEvent.builder()
                    .recipientEmail(booking.getContactEmail())
                    .recipientName(booking.getContactName())
                    .templateName(NotificationTemplateName.PRE_EVENT_REMINDER_1H)
                    .channels(Set.of(NotificationChannel.EMAIL))
                    .variables(Map.of(
                            "userName", booking.getContactName(),
                            "eventTitle", event.getTitle(),
                            "bookingNumber", booking.getBookingNumber()))
                    .build());
            booking.setReminder1hSent(true);
            bookingRepository.save(booking);
            log.info("Sent 1h reminder for booking {} event {}", booking.getBookingNumber(), event.getTitle());
        }
    }
}
