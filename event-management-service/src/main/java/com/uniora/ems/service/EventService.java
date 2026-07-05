package com.uniora.ems.service;

import com.uniora.ems.client.AuthServiceClient;
import com.uniora.ems.dto.req.CancelEventReq;
import com.uniora.ems.dto.req.EventReq;
import com.uniora.ems.dto.req.MyEventsFilterReq;
import com.uniora.ems.entity.EventFaq;
import com.uniora.ems.entity.EventSchedule;
import com.uniora.ems.repo.EventFaqRepository;
import com.uniora.ems.repo.EventScheduleRepository;
import com.uniora.ems.dto.res.AuthUserRes;
import com.uniora.ems.dto.res.EventListRes;
import com.uniora.ems.dto.res.EventRes;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventTag;
import com.uniora.ems.entity.Venue;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.mapper.EventMapper;
import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.BookingItem;
import com.uniora.ems.entity.TicketType;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.ems.repo.BookingItemRepository;
import com.uniora.ems.repo.BookingRepository;
import com.uniora.ems.repo.CurrencyRepository;
import com.uniora.ems.repo.EventCategoryRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventTagRepository;
import com.uniora.ems.repo.EventTypeRepository;
import com.uniora.ems.repo.TicketTypeRepository;
import com.uniora.ems.repo.VenueRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.common.NullAwareBeanUtils;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final EventTagRepository eventTagRepository;
    private final EventMapper eventMapper;
    private final EventTypeRepository eventTypeRepository;
    private final EventCategoryRepository eventCategoryRepository;
    private final VenueRepository venueRepository;
    private final CurrencyRepository currencyRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final TicketTypeService ticketTypeService;
    private final AuthServiceClient authServiceClient;
    private final EventFaqRepository eventFaqRepository;
    private final EventScheduleRepository eventScheduleRepository;
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final AuthenticatedUser authenticatedUser;
    private final NotificationPublisher notificationPublisher;
    private final String className = this.getClass().getName();

    @Transactional
    public Long saveEvent(EventReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        validateDates(req, req.getId() == null);
        EntityLookupUtil.findByIdOrThrow(eventTypeRepository, req.getEventTypeId(), "Event type");
        EntityLookupUtil.findByIdOrThrow(eventCategoryRepository, req.getCategoryId(), "Event category");
        assertVenueOwnership(req.getVenueId());
        if (req.getCurrencyId() != null) {
            EntityLookupUtil.findByIdOrThrow(currencyRepository, req.getCurrencyId(), "Currency");
        }

        Event event;
        boolean isCreate = req.getId() == null;
        if (isCreate) {
            assertCanCreateEvents();
            event = new Event();
            event.setOrganizerId(authenticatedUser.getId());
            event.setStatus(EventStatus.DRAFT);
            event.setSlug(generateSlug(req.getTitle()));
        } else {
            event = EntityLookupUtil.findByIdOrThrow(eventRepository, req.getId(), "Event");
            assertOwnership(event);
            assertNotTerminal(event);
            // Block edits on non-draft events within 24 hours of start.
            if (event.getStatus() != EventStatus.DRAFT) {
                LocalDateTime eventStart = LocalDateTime.of(event.getStartDate(), event.getStartTime());
                if (LocalDateTime.now().plusHours(24).isAfter(eventStart)) {
                    throw new BadRequestException("Events cannot be edited within 24 hours of the start time");
                }
            }
            if (event.getStatus() == EventStatus.DRAFT && !event.getTitle().equals(req.getTitle())) {
                event.setSlug(generateSlug(req.getTitle()));
            }
        }

        // copyNonNullProperties handles every matching-named/typed field (title, description,
        // dates/times, isFree/isPublic, FK ids, etc.); status/slug/organizerId/totalBooked/
        // totalCheckedIn have no equivalent on EventReq so they're untouched by the copy.
        nullAwareBeanUtils.copyNonNullProperties(req, event);
        event = eventRepository.save(event);

        eventTagRepository.deleteByEventId(event.getId());
        saveTags(event.getId(), req.getTags());

        if (isCreate && event.isFree()) {
            ticketTypeService.createFreeEntryTicketType(event.getId(), event.getMaxCapacity());
        }
        return event.getId();
    }

    public Long deleteEvent(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");
        assertOwnership(event);
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BadRequestException("Only draft events can be deleted");
        }
        eventRepository.deleteById(id);
        return id;
    }

    public EventRes getEventById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EventRes res = eventMapper.findDetailById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!res.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You can only view your own events");
        }
        res.setTags(eventTagRepository.findByEventId(id).stream().map(EventTag::getTagName).toList());
        return res;
    }

    public PaginatedRes<EventListRes> getMyEvents(MyEventsFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(
                eventMapper.getMyEvents(authenticatedUser.getId(), req.getSearchValue(), req.getStatus(), req.getPagination()));
    }

    @Transactional
    public Long submitForApproval(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");
        assertOwnership(event);
        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BadRequestException("Only draft events can be submitted for approval");
        }
        if (event.getCoverImageId() == null) {
            throw new BadRequestException("Cover image is required before submitting for approval");
        }
        if (event.getVenueId() == null) {
            throw new BadRequestException("Venue is required before submitting for approval");
        }
        if (!event.isFree() && ticketTypeService.countActiveTicketTypes(id) < 1) {
            throw new BadRequestException("At least one active ticket type is required before submitting for approval");
        }
        event.setStatus(EventStatus.PENDING_APPROVAL);
        event.setRejectionReason(null);
        return eventRepository.save(event).getId();
    }

    @Transactional
    public Long cancelEvent(Long id, CancelEventReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");
        assertOwnership(event);
        assertNotTerminal(event);
        event.setStatus(EventStatus.CANCELLED);
        event.setCancellationReason(req.getReason());
        event.setCancelledAt(LocalDateTime.now());
        eventRepository.save(event);

        // Cancel all active bookings for this event.
        String cancelMsg = "Event cancelled by organizer: " + req.getReason();
        List<Booking> active = bookingRepository.findByEventId(event.getId()).stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING_PAYMENT || b.getStatus() == BookingStatus.CONFIRMED)
                .toList();
        for (Booking booking : active) {
            boolean wasConfirmed = booking.getStatus() == BookingStatus.CONFIRMED;
            if (booking.getStatus() == BookingStatus.PENDING_PAYMENT) {
                bookingItemRepository.findByBookingId(booking.getId()).forEach(item -> {
                    TicketType tt = EntityLookupUtil.findByIdOrThrow(ticketTypeRepository, item.getTicketTypeId(), "Ticket type");
                    tt.setReservedQuantity(Math.max(0, tt.getReservedQuantity() - item.getQuantity()));
                    ticketTypeRepository.save(tt);
                });
            }
            booking.setStatus(BookingStatus.CANCELLED);
            booking.setCancelledAt(LocalDateTime.now());
            booking.setCancelledReason(cancelMsg);
            bookingRepository.save(booking);
            if (wasConfirmed) {
                notificationPublisher.publish(NotificationEvent.builder()
                        .recipientEmail(booking.getContactEmail())
                        .recipientName(booking.getContactName())
                        .templateName(NotificationTemplateName.EVENT_CANCELLED)
                        .channels(Set.of(NotificationChannel.EMAIL))
                        .variables(Map.of(
                                "userName", booking.getContactName(),
                                "eventTitle", event.getTitle(),
                                "bookingNumber", booking.getBookingNumber()))
                        .build());
            }
        }
        return event.getId();
    }

    private void saveTags(Long eventId, List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return;
        }
        tags.stream()
                .filter(tag -> tag != null && !tag.isBlank())
                .map(String::trim)
                .distinct()
                .forEach(tag -> eventTagRepository.save(EventTag.builder().eventId(eventId).tagName(tag).build()));
    }

    private void assertCanCreateEvents() {
        if (!"EVENT_ORGANIZER".equals(authenticatedUser.getUserType())) {
            throw new AccessDeniedException("Only event organizers can create events");
        }
        AuthUserRes user = authServiceClient.getUserById(authenticatedUser.getId());
        if (user == null || !"VERIFIED".equals(user.getVerificationStatus())) {
            throw new AccessDeniedException("Your organizer account must be verified before creating events");
        }
    }

    private void assertVenueOwnership(Long venueId) {
        if (venueId == null) {
            return;
        }
        Venue venue = EntityLookupUtil.findByIdOrThrow(venueRepository, venueId, "Venue");
        if (!venue.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You can only use your own venues");
        }
    }

    private void assertOwnership(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You can only manage your own events");
        }
    }

    private void assertNotTerminal(Event event) {
        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.COMPLETED) {
            throw new BadRequestException("Cannot modify a " + event.getStatus().name().toLowerCase() + " event");
        }
    }

    private void validateDates(EventReq req, boolean isCreate) {
        if (isCreate) {
            LocalDateTime eventStart = LocalDateTime.of(req.getStartDate(), req.getStartTime());
            if (eventStart.isBefore(LocalDateTime.now().plusHours(24))) {
                throw new BadRequestException("Event start date must be at least 24 hours from now");
            }
        }
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw new BadRequestException("End date must be on or after start date");
        }
        if (req.getEndDate().isEqual(req.getStartDate()) && !req.getEndTime().isAfter(req.getStartTime())) {
            throw new BadRequestException("End time must be after start time for single-day events");
        }
        if (req.getRegistrationOpensAt() != null) {
            LocalDateTime eventStart = LocalDateTime.of(req.getStartDate(), req.getStartTime());
            if (!req.getRegistrationOpensAt().isBefore(eventStart)) {
                throw new BadRequestException("Registration must open before the event starts");
            }
        }
    }

    @Transactional
    public Long cloneEvent(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event original = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");
        assertOwnership(original);

        Event clone = new Event();
        nullAwareBeanUtils.copyNonNullProperties(original, clone);
        clone.setId(null);
        clone.setTitle("Copy of " + original.getTitle());
        clone.setSlug(generateSlug("Copy of " + original.getTitle()));
        clone.setStatus(EventStatus.DRAFT);
        clone.setTotalBooked(0);
        clone.setTotalCheckedIn(0);
        clone.setAlert50Sent(false);
        clone.setAlert80Sent(false);
        clone = eventRepository.save(clone);

        // Clone tags
        Long cloneId = clone.getId();
        eventTagRepository.findByEventId(id).forEach(tag -> {
            EventTag newTag = new EventTag();
            nullAwareBeanUtils.copyNonNullProperties(tag, newTag);
            newTag.setId(null);
            newTag.setEventId(cloneId);
            eventTagRepository.save(newTag);
        });

        // Clone ticket types
        ticketTypeRepository.findByEventId(id).forEach(tt -> {
            com.uniora.ems.entity.TicketType newTt = new com.uniora.ems.entity.TicketType();
            nullAwareBeanUtils.copyNonNullProperties(tt, newTt);
            newTt.setId(null);
            newTt.setEventId(cloneId);
            newTt.setSoldQuantity(0);
            newTt.setReservedQuantity(0);
            ticketTypeRepository.save(newTt);
        });

        // Clone FAQs
        eventFaqRepository.findByEventIdOrderByDisplayOrderAsc(id).forEach(faq -> {
            EventFaq newFaq = new EventFaq();
            nullAwareBeanUtils.copyNonNullProperties(faq, newFaq);
            newFaq.setId(null);
            newFaq.setEventId(cloneId);
            eventFaqRepository.save(newFaq);
        });

        // Clone schedule sessions
        eventScheduleRepository.findByEventIdOrderBySessionDateAscStartTimeAscDisplayOrderAsc(id).forEach(session -> {
            EventSchedule newSession = new EventSchedule();
            nullAwareBeanUtils.copyNonNullProperties(session, newSession);
            newSession.setId(null);
            newSession.setEventId(cloneId);
            eventScheduleRepository.save(newSession);
        });

        return cloneId;
    }

    private String generateSlug(String title) {
        String base = title.toLowerCase().trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("[\\s-]+", "-");
        if (base.isBlank()) {
            base = "event";
        }
        String slug = base;
        while (eventRepository.existsBySlug(slug)) {
            slug = base + "-" + UUID.randomUUID().toString().substring(0, 4);
        }
        return slug;
    }
}
