package com.uniora.ems.service;

import com.uniora.ems.dto.req.ScanTicketReq;
import com.uniora.ems.dto.res.ScanTicketRes;
import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.EventStaff;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.ems.enums.EventRole;
import com.uniora.ems.enums.StaffStatus;
import com.uniora.ems.repo.BookingRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.EventStaffRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TicketScanService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final EventStaffRepository eventStaffRepository;
    private final NotificationPublisher notificationPublisher;
    private final String className = this.getClass().getName();

    @Transactional
    public ScanTicketRes scan(Long eventId, Long staffIdentityId, ScanTicketReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");

        EventStaff assignment = eventStaffRepository.findByEventIdAndStaffIdentityId(eventId, staffIdentityId)
                .stream()
                .filter(a -> a.getStatus() == StaffStatus.ACCEPTED || a.getStatus() == StaffStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("You are not assigned to this event"));

        boolean canScan = assignment.getEventRole() == EventRole.GATE_KEEPER || assignment.isCanScanTickets();
        if (!canScan) {
            throw new AccessDeniedException("You do not have ticket scanning permission for this event");
        }
        Booking booking = bookingRepository.findByBookingNumber(req.getBookingNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + req.getBookingNumber()));

        if (!booking.getEventId().equals(eventId)) {
            throw new BadRequestException("This ticket does not belong to this event");
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Booking is not confirmed (status: " + booking.getStatus() + ")");
        }

        boolean alreadyCheckedIn = booking.getCheckedInAt() != null;
        if (!alreadyCheckedIn) {
            booking.setCheckedInAt(LocalDateTime.now());
            booking.setCheckedInByStaffId(staffIdentityId);
            bookingRepository.save(booking);
            event.setTotalCheckedIn(event.getTotalCheckedIn() + 1);
            eventRepository.save(event);

            notificationPublisher.publish(NotificationEvent.builder()
                    .recipientEmail(booking.getContactEmail())
                    .recipientName(booking.getContactName())
                    .templateName(NotificationTemplateName.TICKET_CHECKED_IN)
                    .channels(Set.of(NotificationChannel.EMAIL, NotificationChannel.IN_APP))
                    .variables(Map.of(
                            "userName", booking.getContactName(),
                            "bookingNumber", booking.getBookingNumber(),
                            "eventTitle", event.getTitle()))
                    .build());
        }

        return ScanTicketRes.builder()
                .bookingNumber(booking.getBookingNumber())
                .contactName(booking.getContactName())
                .contactEmail(booking.getContactEmail())
                .eventTitle(event.getTitle())
                .alreadyCheckedIn(alreadyCheckedIn)
                .checkedInAt(booking.getCheckedInAt())
                .status(booking.getStatus().name())
                .build();
    }
}
