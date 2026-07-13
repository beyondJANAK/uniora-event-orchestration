package com.uniora.ems.service;

import com.uniora.ems.dto.req.AdminBookingFilterReq;
import com.uniora.ems.dto.req.MarkRefundedReq;
import com.uniora.ems.dto.req.RecordPayoutReq;
import com.uniora.ems.dto.res.BookingListRes;
import com.uniora.ems.dto.res.OrganizerEarningsRes;
import com.uniora.ems.dto.res.PayoutAccountRes;
import com.uniora.ems.dto.res.PayoutRes;
import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.OrganizerPayoutAccount;
import com.uniora.ems.entity.Payout;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.enums.PaymentStatus;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.ems.repo.BookingRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.OrganizerPayoutAccountRepository;
import com.uniora.ems.repo.PaymentRepository;
import com.uniora.ems.repo.PayoutRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.event.NotificationEvent;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import com.uniora.shared_library.enums.notification.NotificationTemplateName;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.messaging.NotificationPublisher;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminBookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final PaymentRepository paymentRepository;
    private final PayoutRepository payoutRepository;
    private final OrganizerPayoutAccountRepository payoutAccountRepository;
    private final AuthenticatedUser authenticatedUser;
    private final NotificationPublisher notificationPublisher;
    private final String className = this.getClass().getName();

    public PaginatedRes<BookingListRes> listAllBookings(AdminBookingFilterReq filter, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Page<Booking> page = (filter.getStatus() == null || filter.getStatus().isBlank())
                ? bookingRepository.findAll(filter.getPageable())
                : bookingRepository.findByStatus(BookingStatus.valueOf(filter.getStatus()), filter.getPageable());
        Page<BookingListRes> mapped = page.map(this::toBookingListRes);
        return PaginatedResHandler.getPaginatedDataV1(mapped);
    }

    public OrganizerEarningsRes getOrganizerEarnings(Long organizerId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        List<Event> events = eventRepository.findByOrganizerId(organizerId);
        List<Long> eventIds = events.stream().map(Event::getId).toList();
        List<Booking> pending = eventIds.isEmpty() ? List.of() : bookingRepository.findByEventIdIn(eventIds).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED && b.getPayoutId() == null)
                .toList();
        BigDecimal pendingAmount = pending.stream().map(Booking::getOrganizerNetAmount).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<PayoutRes> history = payoutRepository.findByOrganizerIdOrderByPaidAtDesc(organizerId).stream()
                .map(p -> PayoutRes.builder().id(p.getId()).amount(p.getAmount()).bookingCount(p.getBookingCount()).note(p.getNote()).paidAt(p.getPaidAt()).build())
                .toList();

        OrganizerPayoutAccount account = payoutAccountRepository.findByOrganizerId(organizerId).orElse(null);
        PayoutAccountRes payoutAccountRes = account == null ? null : PayoutAccountRes.builder()
                .organizerId(account.getOrganizerId())
                .payoutMethod(account.getPayoutMethod() != null ? account.getPayoutMethod().name() : null)
                .bankName(account.getBankName())
                .accountHolderName(account.getAccountHolderName())
                .accountNumber(account.getAccountNumber())
                .walletId(account.getWalletId())
                .build();

        // Check if any events with unpaid-out confirmed bookings are not yet completed.
        boolean hasUncompletedEvents = !pending.isEmpty() && pending.stream().anyMatch(b ->
                events.stream().filter(e -> e.getId().equals(b.getEventId()))
                        .anyMatch(e -> e.getStatus() != EventStatus.COMPLETED));

        return OrganizerEarningsRes.builder()
                .organizerId(organizerId)
                .pendingAmount(pendingAmount)
                .pendingBookingCount(pending.size())
                .payoutHistory(history)
                .payoutAccount(payoutAccountRes)
                .hasUncompletedEvents(hasUncompletedEvents)
                .build();
    }

    @Transactional
    public PayoutRes recordPayout(Long organizerId, RecordPayoutReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        OrganizerPayoutAccount account = payoutAccountRepository.findByOrganizerId(organizerId).orElse(null);
        if (account == null) {
            throw new BadRequestException("This organizer has not set up a payout account. Ask them to add their payout account details before processing a payout.");
        }
        List<Event> events = eventRepository.findByOrganizerId(organizerId);
        List<Long> eventIds = events.stream().map(Event::getId).toList();
        List<Booking> pending = eventIds.isEmpty() ? List.of() : bookingRepository.findByEventIdIn(eventIds).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED && b.getPayoutId() == null)
                .toList();
        if (pending.isEmpty()) {
            throw new BadRequestException("This organizer has no pending earnings to pay out");
        }
        // Only pay out earnings from completed events.
        List<Booking> payable = pending.stream().filter(b ->
                events.stream().filter(e -> e.getId().equals(b.getEventId()))
                        .anyMatch(e -> e.getStatus() == EventStatus.COMPLETED))
                .toList();
        if (payable.isEmpty()) {
            throw new BadRequestException("Payouts can only be processed after the event has been completed. No completed events with pending earnings found.");
        }

        BigDecimal amount = payable.stream().map(Booking::getOrganizerNetAmount).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        Payout payout = Payout.builder()
                .organizerId(organizerId)
                .amount(amount)
                .bookingCount(payable.size())
                .note(req.getNote())
                .paidAt(LocalDateTime.now())
                .paidBy(authenticatedUser.getId())
                .build();
        payout = payoutRepository.save(payout);

        for (Booking booking : payable) {
            booking.setPayoutId(payout.getId());
            bookingRepository.save(booking);
        }

        notificationPublisher.publish(NotificationEvent.builder()
                .userId(organizerId)
                .templateName(NotificationTemplateName.PAYOUT_PROCESSED)
                .channels(Set.of(NotificationChannel.EMAIL, NotificationChannel.IN_APP))
                .variables(Map.of(
                        "amount", amount.toPlainString(),
                        "bookingCount", String.valueOf(pending.size())))
                .build());

        return PayoutRes.builder().id(payout.getId()).amount(payout.getAmount()).bookingCount(payout.getBookingCount()).note(payout.getNote()).paidAt(payout.getPaidAt()).build();
    }

    @Transactional
    public BookingListRes markRefunded(Long bookingId, MarkRefundedReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Booking booking = EntityLookupUtil.findByIdOrThrow(bookingRepository, bookingId, "Booking");
        if (booking.getStatus() != BookingStatus.CANCELLED) {
            throw new BadRequestException("Only cancelled bookings can be marked as refunded");
        }
        boolean wasEverPaid = paymentRepository.findByBookingId(bookingId).stream()
                .anyMatch(p -> p.getStatus() == PaymentStatus.SUCCESS);
        if (!wasEverPaid) {
            throw new BadRequestException("This booking was never paid — no refund is applicable");
        }
        booking.setStatus(BookingStatus.REFUNDED);
        booking.setRefundedAt(LocalDateTime.now());
        String refundNote = req != null && req.getNote() != null ? req.getNote() : "";
        booking.setRefundNote(refundNote.isBlank() ? null : refundNote);
        bookingRepository.save(booking);

        Event event = eventRepository.findById(booking.getEventId()).orElse(null);
        notificationPublisher.publish(NotificationEvent.builder()
                .recipientEmail(booking.getContactEmail())
                .recipientName(booking.getContactName())
                .templateName(NotificationTemplateName.REFUND_PROCESSED)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "userName", booking.getContactName(),
                        "bookingNumber", booking.getBookingNumber(),
                        "eventTitle", event != null ? event.getTitle() : "",
                        "refundNote", refundNote))
                .build());

        return toBookingListRes(booking);
    }

    private BookingListRes toBookingListRes(Booking booking) {
        Event event = eventRepository.findById(booking.getEventId()).orElse(null);
        boolean paymentConfirmed = paymentRepository.findByBookingId(booking.getId()).stream()
                .anyMatch(p -> p.getStatus() == PaymentStatus.SUCCESS);
        return BookingListRes.builder()
                .id(booking.getId())
                .bookingNumber(booking.getBookingNumber())
                .eventId(booking.getEventId())
                .eventTitle(event != null ? event.getTitle() : null)
                .contactName(booking.getContactName())
                .contactEmail(booking.getContactEmail())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus().name())
                .createdDate(booking.getCreatedDate())
                .cancelledAt(booking.getCancelledAt())
                .cancelledReason(booking.getCancelledReason())
                .refundedAt(booking.getRefundedAt())
                .refundNote(booking.getRefundNote())
                .paymentConfirmed(paymentConfirmed)
                .payoutId(booking.getPayoutId())
                .refundAccountType(booking.getRefundAccountType())
                .refundBankName(booking.getRefundBankName())
                .refundAccountHolderName(booking.getRefundAccountHolderName())
                .refundAccountNumber(booking.getRefundAccountNumber())
                .refundWalletId(booking.getRefundWalletId())
                .build();
    }
}
