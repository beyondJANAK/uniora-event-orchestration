package com.uniora.ems.service;

import com.uniora.ems.dto.res.WaitlistEntryRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.WaitlistEntry;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.enums.WaitlistStatus;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.WaitlistEntryRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WaitlistService {

    private final WaitlistEntryRepository waitlistEntryRepository;
    private final EventRepository eventRepository;
    private final AuthenticatedUser authenticatedUser;
    private final NotificationPublisher notificationPublisher;
    private final String className = this.getClass().getName();

    @Transactional
    public WaitlistEntryRes joinWaitlist(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        if (event.getStatus() != EventStatus.SOLD_OUT) {
            throw new BadRequestException("Waitlist is only available for sold-out events");
        }
        Optional<WaitlistEntry> existing = waitlistEntryRepository
                .findByEventIdAndCustomerId(eventId, authenticatedUser.getId());
        if (existing.isPresent() && existing.get().getStatus() != WaitlistStatus.CANCELLED) {
            throw new BadRequestException("You are already on the waitlist for this event");
        }
        int position = waitlistEntryRepository.countByEventIdAndStatus(eventId, WaitlistStatus.WAITING) + 1;
        WaitlistEntry entry = WaitlistEntry.builder()
                .eventId(eventId)
                .customerId(authenticatedUser.getId())
                .contactEmail(authenticatedUser.getEmail())
                .contactName(authenticatedUser.getUsername())
                .position(position)
                .status(WaitlistStatus.WAITING)
                .build();
        entry = waitlistEntryRepository.save(entry);
        return toRes(entry, event.getTitle(), event.getSlug());
    }

    @Transactional
    public void leaveWaitlist(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        WaitlistEntry entry = waitlistEntryRepository
                .findByEventIdAndCustomerId(eventId, authenticatedUser.getId())
                .orElseThrow(() -> new BadRequestException("You are not on the waitlist for this event"));
        if (entry.getStatus() == WaitlistStatus.CANCELLED) {
            throw new BadRequestException("You are not on the waitlist for this event");
        }
        entry.setStatus(WaitlistStatus.CANCELLED);
        waitlistEntryRepository.save(entry);
    }

    public List<WaitlistEntryRes> getMyEntries(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return waitlistEntryRepository.findByCustomerIdOrderByCreatedDateDesc(authenticatedUser.getId())
                .stream().map(e -> {
                    Event event = eventRepository.findById(e.getEventId()).orElse(null);
                    String title = event != null ? event.getTitle() : null;
                    String slug = event != null ? event.getSlug() : null;
                    return toRes(e, title, slug);
                }).toList();
    }

    public int getWaitlistCount(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return waitlistEntryRepository.countByEventIdAndStatus(eventId, WaitlistStatus.WAITING);
    }

    @Transactional
    public void notifyNext(Long eventId) {
        List<WaitlistEntry> waiting = waitlistEntryRepository
                .findByEventIdAndStatusOrderByPositionAsc(eventId, WaitlistStatus.WAITING);
        if (waiting.isEmpty()) return;
        WaitlistEntry next = waiting.get(0);
        next.setStatus(WaitlistStatus.NOTIFIED);
        next.setNotifiedAt(LocalDateTime.now());
        waitlistEntryRepository.save(next);
        Event event = eventRepository.findById(eventId).orElse(null);
        String eventTitle = event != null ? event.getTitle() : "the event";
        notificationPublisher.publish(NotificationEvent.builder()
                .recipientEmail(next.getContactEmail())
                .recipientName(next.getContactName())
                .templateName(NotificationTemplateName.WAITLIST_SPOT_AVAILABLE)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "userName", next.getContactName(),
                        "eventTitle", eventTitle))
                .build());
    }

    private WaitlistEntryRes toRes(WaitlistEntry e, String eventTitle, String eventSlug) {
        return WaitlistEntryRes.builder()
                .id(e.getId())
                .eventId(e.getEventId())
                .eventTitle(eventTitle)
                .eventSlug(eventSlug)
                .position(e.getPosition())
                .status(e.getStatus())
                .notifiedAt(e.getNotifiedAt())
                .createdDate(e.getCreatedDate())
                .build();
    }
}
