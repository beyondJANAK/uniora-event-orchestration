package com.uniora.ems.service;

import com.uniora.ems.dto.req.BookingItemReq;
import com.uniora.ems.dto.req.CancelBookingReq;
import com.uniora.ems.dto.req.CreateBookingReq;
import com.uniora.ems.dto.req.InitiatePaymentReq;
import com.uniora.ems.dto.res.BookingItemRes;
import com.uniora.ems.dto.res.BookingListRes;
import com.uniora.ems.dto.res.BookingRes;
import com.uniora.ems.dto.res.InitiatePaymentRes;
import com.uniora.ems.dto.res.PaymentRes;
import com.uniora.ems.dto.res.ReceiptRes;
import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.BookingItem;
import com.uniora.ems.entity.Currency;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.Payment;
import com.uniora.ems.entity.PlatformSetting;
import com.uniora.ems.entity.TicketType;
import com.uniora.ems.entity.Venue;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.ems.enums.EventStatus;
import com.uniora.ems.enums.PaymentGateway;
import com.uniora.ems.enums.PaymentStatus;
import com.uniora.ems.repo.BookingItemRepository;
import com.uniora.ems.repo.BookingRepository;
import com.uniora.ems.repo.CurrencyRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.PaymentRepository;
import com.uniora.ems.repo.TicketTypeRepository;
import com.uniora.ems.repo.VenueRepository;
import com.uniora.ems.service.payment.GatewayInitiateResult;
import com.uniora.ems.service.payment.GatewayVerifyResult;
import com.uniora.ems.service.payment.PaymentGatewayService;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.cloud.context.config.annotation.RefreshScope;

@Service
@RefreshScope
@RequiredArgsConstructor
public class BookingService {

    private static final int HOLD_MINUTES = 15;

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final PaymentRepository paymentRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final CurrencyRepository currencyRepository;
    private final PlatformSettingService platformSettingService;
    private final AuthenticatedUser authenticatedUser;
    private final NotificationPublisher notificationPublisher;
    private final List<PaymentGatewayService> paymentGatewayServices;
    private final WaitlistService waitlistService;
    private final DiscountCodeService discountCodeService;
    private final String className = this.getClass().getName();

    @Value("${app.api-base-url:http://localhost:8080/event}")
    private String apiBaseUrl;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    private Map<PaymentGateway, PaymentGatewayService> gatewayServiceMap;

    private Map<PaymentGateway, PaymentGatewayService> gatewayServices() {
        if (gatewayServiceMap == null) {
            gatewayServiceMap = new HashMap<>();
            paymentGatewayServices.forEach(s -> gatewayServiceMap.put(s.getGateway(), s));
        }
        return gatewayServiceMap;
    }

    @Transactional
    public BookingRes createBooking(CreateBookingReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, req.getEventId(), "Event");
        if (!event.isActive() || !event.isPublic() || (event.getStatus() != EventStatus.PUBLISHED && event.getStatus() != EventStatus.ONGOING)) {
            throw new BadRequestException("This event is not currently open for booking");
        }

        if (!event.isFree()) {
            Currency currency = event.getCurrencyId() != null ? currencyRepository.findById(event.getCurrencyId()).orElse(null) : null;
            if (currency == null || !"NPR".equalsIgnoreCase(currency.getCode())) {
                throw new BadRequestException("Online payment is currently only available for NPR-priced events");
            }
        }

        List<BookingItem> items = new java.util.ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (BookingItemReq itemReq : req.getItems()) {
            TicketType ticketType = EntityLookupUtil.findByIdOrThrow(ticketTypeRepository, itemReq.getTicketTypeId(), "Ticket type");
            if (!ticketType.getEventId().equals(event.getId()) || !ticketType.isActive()) {
                throw new ResourceNotFoundException("Ticket type not found for this event");
            }
            int quantity = itemReq.getQuantity();
            if (quantity < ticketType.getMinPerOrder() || (ticketType.getMaxPerOrder() > 0 && quantity > ticketType.getMaxPerOrder())) {
                throw new BadRequestException("Quantity for " + ticketType.getName() + " must be between " + ticketType.getMinPerOrder() + " and " + ticketType.getMaxPerOrder());
            }
            LocalDateTime now = LocalDateTime.now();
            if (ticketType.getSaleStartDate() != null && now.isBefore(ticketType.getSaleStartDate())) {
                throw new BadRequestException("Tickets for \"" + ticketType.getName() + "\" are not on sale yet");
            }
            if (ticketType.getSaleEndDate() != null && now.isAfter(ticketType.getSaleEndDate())) {
                throw new BadRequestException("Tickets for \"" + ticketType.getName() + "\" are no longer on sale");
            }
            int available = ticketType.getTotalQuantity() - ticketType.getSoldQuantity() - ticketType.getReservedQuantity();
            if (quantity > available) {
                throw new BadRequestException("Not enough tickets available for " + ticketType.getName());
            }

            ticketType.setReservedQuantity(ticketType.getReservedQuantity() + quantity);
            ticketTypeRepository.save(ticketType);

            BigDecimal subtotal = ticketType.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(subtotal);

            items.add(BookingItem.builder()
                    .ticketTypeId(ticketType.getId())
                    .ticketTypeNameSnapshot(ticketType.getName())
                    .unitPrice(ticketType.getPrice())
                    .quantity(quantity)
                    .subtotal(subtotal)
                    .build());
        }

        // Apply promo code discount if provided
        BigDecimal discountAmount = BigDecimal.ZERO;
        String appliedPromoCode = null;
        if (req.getPromoCode() != null && !req.getPromoCode().isBlank()) {
            discountAmount = discountCodeService.applyCode(req.getPromoCode().trim(), event.getId(), totalAmount);
            appliedPromoCode = req.getPromoCode().trim().toUpperCase();
            totalAmount = totalAmount.subtract(discountAmount).max(BigDecimal.ZERO);
        }

        boolean freeBooking = totalAmount.compareTo(BigDecimal.ZERO) == 0;
        Booking booking = Booking.builder()
                .eventId(event.getId())
                .customerId(authenticatedUser.getId())
                .status(freeBooking ? BookingStatus.CONFIRMED : BookingStatus.PENDING_PAYMENT)
                .totalAmount(totalAmount)
                .discountCode(appliedPromoCode)
                .discountAmount(discountAmount)
                .currencyId(event.getCurrencyId())
                .contactName(req.getContactName())
                .contactEmail(req.getContactEmail())
                .contactPhone(req.getContactPhone())
                .expiresAt(freeBooking ? null : LocalDateTime.now().plusMinutes(HOLD_MINUTES))
                .build();
        booking = bookingRepository.save(booking);
        booking.setBookingNumber("UNI" + String.format("%08d", booking.getId()));

        for (BookingItem item : items) {
            item.setBookingId(booking.getId());
        }
        bookingItemRepository.saveAll(items);

        if (freeBooking) {
            confirmBookingInternal(booking, items, urn);
        } else {
            bookingRepository.save(booking);
        }

        return toBookingRes(booking, items, null);
    }

    @Transactional
    public InitiatePaymentRes initiatePayment(Long bookingId, InitiatePaymentReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Booking booking = EntityLookupUtil.findByIdOrThrow(bookingRepository, bookingId, "Booking");
        assertOwnsBooking(booking);
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new BadRequestException("This booking cannot be paid for in its current state");
        }
        if (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("This booking has expired - please create a new one");
        }

        PaymentGateway gateway;
        try {
            gateway = PaymentGateway.valueOf(req.getGateway().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unsupported payment gateway: " + req.getGateway());
        }
        PaymentGatewayService gatewayService = gatewayServices().get(gateway);
        if (gatewayService == null) {
            throw new BadRequestException("Unsupported payment gateway: " + req.getGateway());
        }

        String merchantTxnId = booking.getBookingNumber() + "-" + System.currentTimeMillis();
        Payment payment = Payment.builder()
                .bookingId(booking.getId())
                .gateway(gateway)
                .merchantTxnId(merchantTxnId)
                .amount(booking.getTotalAmount())
                .status(PaymentStatus.INITIATED)
                .build();
        payment = paymentRepository.save(payment);

        String callbackBase = apiBaseUrl + "/api/v1/bookings/payment/" + gateway.name().toLowerCase() + "/callback/" + merchantTxnId;
        String successUrl = callbackBase + "/success";
        String failureUrl = callbackBase + "/failure";

        GatewayInitiateResult result = gatewayService.initiate(payment, booking, successUrl, failureUrl);
        if (result.getGatewayRef() != null) {
            payment.setGatewayRef(result.getGatewayRef());
            paymentRepository.save(payment);
        }

        return InitiatePaymentRes.builder()
                .bookingId(booking.getId())
                .paymentId(payment.getId())
                .gateway(gateway.name())
                .formUrl(result.getFormUrl())
                .formFields(result.getFormFields())
                .paymentUrl(result.getPaymentUrl())
                .build();
    }

    public record CallbackResult(Long bookingId, boolean success) {}

    @Transactional
    public CallbackResult handleGatewayCallback(String gatewayName, String merchantTxnId, String outcome, Map<String, String> params, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        PaymentGateway gateway;
        try {
            gateway = PaymentGateway.valueOf(gatewayName.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unsupported payment gateway: " + gatewayName);
        }

        if (merchantTxnId == null) {
            throw new BadRequestException("Missing payment reference in gateway callback");
        }
        Payment payment = paymentRepository.findByMerchantTxnId(merchantTxnId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for reference " + merchantTxnId));

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return new CallbackResult(payment.getBookingId(), true);
        }

        if ("failure".equals(outcome)) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Payment cancelled or failed at the gateway");
            paymentRepository.save(payment);
            return new CallbackResult(payment.getBookingId(), false);
        }

        GatewayVerifyResult result = gatewayServices().get(gateway).verify(payment, params);
        payment.setRawResponse(result.getRawResponse());
        if (result.isSuccess()) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setGatewayRef(result.getGatewayRef());
            payment.setVerifiedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            Booking booking = EntityLookupUtil.findByIdOrThrow(bookingRepository, payment.getBookingId(), "Booking");
            List<BookingItem> items = bookingItemRepository.findByBookingId(booking.getId());
            confirmBookingInternal(booking, items, urn);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(result.getFailureReason());
            paymentRepository.save(payment);
        }
        return new CallbackResult(payment.getBookingId(), result.isSuccess());
    }

    private void confirmBookingInternal(Booking booking, List<BookingItem> items, String urn) {
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return;
        }
        PlatformSetting settings = platformSettingService.getOrCreate();
        BigDecimal pct = booking.getTotalAmount().compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : settings.getCommissionPercentage();
        BigDecimal fee = booking.getTotalAmount().multiply(pct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal net = booking.getTotalAmount().subtract(fee);

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPlatformFeePercentage(pct);
        booking.setPlatformFeeAmount(fee);
        booking.setOrganizerNetAmount(net);
        bookingRepository.save(booking);

        int totalQuantity = 0;
        for (BookingItem item : items) {
            TicketType ticketType = EntityLookupUtil.findByIdOrThrow(ticketTypeRepository, item.getTicketTypeId(), "Ticket type");
            ticketType.setReservedQuantity(Math.max(0, ticketType.getReservedQuantity() - item.getQuantity()));
            ticketType.setSoldQuantity(ticketType.getSoldQuantity() + item.getQuantity());
            ticketTypeRepository.save(ticketType);
            totalQuantity += item.getQuantity();
        }

        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, booking.getEventId(), "Event");
        event.setTotalBooked(event.getTotalBooked() + totalQuantity);
        eventRepository.save(event);

        notificationPublisher.publish(NotificationEvent.builder()
                .recipientEmail(booking.getContactEmail())
                .recipientName(booking.getContactName())
                .templateName(NotificationTemplateName.BOOKING_CONFIRMED)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "userName", booking.getContactName(),
                        "bookingNumber", booking.getBookingNumber(),
                        "eventTitle", event.getTitle(),
                        "totalAmount", booking.getTotalAmount().toPlainString()))
                .build());
    }

    public List<BookingListRes> getMyBookings(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return bookingRepository.findByCustomerId(authenticatedUser.getId()).stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .map(this::toBookingListRes)
                .toList();
    }

    public BookingRes getBookingDetail(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Booking booking = EntityLookupUtil.findByIdOrThrow(bookingRepository, id, "Booking");
        assertOwnsBooking(booking);
        List<BookingItem> items = bookingItemRepository.findByBookingId(booking.getId());
        Payment latestPayment = paymentRepository.findTopByBookingIdOrderByIdDesc(booking.getId()).orElse(null);
        return toBookingRes(booking, items, latestPayment);
    }

    public ReceiptRes getReceipt(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Booking booking = EntityLookupUtil.findByIdOrThrow(bookingRepository, id, "Booking");
        assertOwnsBooking(booking);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Receipt is only available for confirmed bookings");
        }
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, booking.getEventId(), "Event");
        Venue venue = event.getVenueId() != null ? venueRepository.findById(event.getVenueId()).orElse(null) : null;
        Currency currency = booking.getCurrencyId() != null ? currencyRepository.findById(booking.getCurrencyId()).orElse(null) : null;
        List<BookingItem> items = bookingItemRepository.findByBookingId(booking.getId());
        Payment successfulPayment = paymentRepository.findByBookingId(booking.getId()).stream()
                .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
                .findFirst().orElse(null);

        return ReceiptRes.builder()
                .bookingNumber(booking.getBookingNumber())
                .eventTitle(event.getTitle())
                .eventStartDate(event.getStartDate())
                .eventStartTime(event.getStartTime())
                .venueName(venue != null ? venue.getName() : null)
                .venueCity(venue != null ? venue.getCity() : null)
                .items(items.stream().map(this::toBookingItemRes).toList())
                .totalAmount(booking.getTotalAmount())
                .currencyCode(currency != null ? currency.getCode() : null)
                .paymentGateway(successfulPayment != null ? successfulPayment.getGateway().name() : "FREE")
                .paymentRef(successfulPayment != null ? successfulPayment.getGatewayRef() : null)
                .paidAt(successfulPayment != null ? successfulPayment.getVerifiedAt() : booking.getCreatedDate())
                .contactName(booking.getContactName())
                .contactEmail(booking.getContactEmail())
                .build();
    }

    @Transactional
    public void cancelBooking(Long bookingId, CancelBookingReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Booking booking = EntityLookupUtil.findByIdOrThrow(bookingRepository, bookingId, "Booking");
        assertOwnsBooking(booking);

        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.REFUNDED || booking.getStatus() == BookingStatus.EXPIRED) {
            throw new BadRequestException("This booking cannot be cancelled in its current state");
        }
        if (booking.getCheckedInAt() != null) {
            throw new BadRequestException("This ticket has already been checked in and cannot be cancelled");
        }

        // Block cancellation within 24 hours of event start.
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, booking.getEventId(), "Event");
        LocalDateTime eventStart = LocalDateTime.of(event.getStartDate(), event.getStartTime());
        if (LocalDateTime.now().plusHours(24).isAfter(eventStart)) {
            throw new BadRequestException("Bookings cannot be cancelled within 24 hours of the event start time");
        }

        List<BookingItem> items = bookingItemRepository.findByBookingId(booking.getId());

        if (booking.getStatus() == BookingStatus.PENDING_PAYMENT) {
            for (BookingItem item : items) {
                TicketType ticketType = EntityLookupUtil.findByIdOrThrow(ticketTypeRepository, item.getTicketTypeId(), "Ticket type");
                ticketType.setReservedQuantity(Math.max(0, ticketType.getReservedQuantity() - item.getQuantity()));
                ticketTypeRepository.save(ticketType);
            }
        } else if (booking.getStatus() == BookingStatus.CONFIRMED) {
            int totalQuantity = 0;
            for (BookingItem item : items) {
                TicketType ticketType = EntityLookupUtil.findByIdOrThrow(ticketTypeRepository, item.getTicketTypeId(), "Ticket type");
                ticketType.setSoldQuantity(Math.max(0, ticketType.getSoldQuantity() - item.getQuantity()));
                ticketTypeRepository.save(ticketType);
                totalQuantity += item.getQuantity();
            }
            event.setTotalBooked(Math.max(0, event.getTotalBooked() - totalQuantity));
            eventRepository.save(event);
            // If the event was SOLD_OUT, freed tickets may open slots again — revert to PUBLISHED.
            if (event.getStatus() == EventStatus.SOLD_OUT) {
                event.setStatus(EventStatus.PUBLISHED);
                eventRepository.save(event);
            }
            // Capture refund account details provided by the customer.
            if (req != null) {
                booking.setRefundAccountType(req.getRefundAccountType());
                booking.setRefundBankName(req.getRefundBankName());
                booking.setRefundAccountHolderName(req.getRefundAccountHolderName());
                booking.setRefundAccountNumber(req.getRefundAccountNumber());
                booking.setRefundWalletId(req.getRefundWalletId());
            }
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancelledReason(req != null && req.getReason() != null ? req.getReason() : "Cancelled by customer");
        bookingRepository.save(booking);

        notificationPublisher.publish(NotificationEvent.builder()
                .recipientEmail(booking.getContactEmail())
                .recipientName(booking.getContactName())
                .templateName(NotificationTemplateName.BOOKING_CANCELLED)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "userName", booking.getContactName(),
                        "bookingNumber", booking.getBookingNumber(),
                        "eventTitle", event.getTitle()))
                .build());

        // A spot has opened for a previously CONFIRMED booking — notify the next person on the waitlist.
        waitlistService.notifyNext(booking.getEventId());
    }

    // Called by TicketReservationScheduler - finds PENDING_PAYMENT bookings past their hold
    // window, marks them EXPIRED, and releases the ticket quantities they had reserved.
    @Transactional
    public int expireStaleBookings() {
        LocalDateTime now = LocalDateTime.now();
        List<Booking> stale = bookingRepository.findByStatus(BookingStatus.PENDING_PAYMENT).stream()
                .filter(b -> b.getExpiresAt() != null && b.getExpiresAt().isBefore(now))
                .toList();
        for (Booking booking : stale) {
            List<BookingItem> items = bookingItemRepository.findByBookingId(booking.getId());
            for (BookingItem item : items) {
                TicketType ticketType = EntityLookupUtil.findByIdOrThrow(ticketTypeRepository, item.getTicketTypeId(), "Ticket type");
                ticketType.setReservedQuantity(Math.max(0, ticketType.getReservedQuantity() - item.getQuantity()));
                ticketTypeRepository.save(ticketType);
            }
            booking.setStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);
        }
        return stale.size();
    }

    private void assertOwnsBooking(Booking booking) {
        if (!booking.getCustomerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You do not have access to this booking");
        }
    }

    private BookingListRes toBookingListRes(Booking booking) {
        Event event = eventRepository.findById(booking.getEventId()).orElse(null);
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
                .build();
    }

    private BookingRes toBookingRes(Booking booking, List<BookingItem> items, Payment latestPayment) {
        Event event = eventRepository.findById(booking.getEventId()).orElse(null);
        Currency currency = booking.getCurrencyId() != null ? currencyRepository.findById(booking.getCurrencyId()).orElse(null) : null;
        return BookingRes.builder()
                .id(booking.getId())
                .bookingNumber(booking.getBookingNumber())
                .eventId(booking.getEventId())
                .eventTitle(event != null ? event.getTitle() : null)
                .status(booking.getStatus().name())
                .totalAmount(booking.getTotalAmount())
                .platformFeeAmount(booking.getPlatformFeeAmount())
                .organizerNetAmount(booking.getOrganizerNetAmount())
                .currencyCode(currency != null ? currency.getCode() : null)
                .contactName(booking.getContactName())
                .contactEmail(booking.getContactEmail())
                .contactPhone(booking.getContactPhone())
                .expiresAt(booking.getExpiresAt())
                .createdDate(booking.getCreatedDate())
                .cancelledAt(booking.getCancelledAt())
                .cancelledReason(booking.getCancelledReason())
                .checkedInAt(booking.getCheckedInAt())
                .items(items.stream().map(this::toBookingItemRes).toList())
                .latestPayment(latestPayment != null ? toPaymentRes(latestPayment) : null)
                .build();
    }

    private BookingItemRes toBookingItemRes(BookingItem item) {
        return BookingItemRes.builder()
                .id(item.getId())
                .ticketTypeId(item.getTicketTypeId())
                .ticketTypeNameSnapshot(item.getTicketTypeNameSnapshot())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }

    private PaymentRes toPaymentRes(Payment payment) {
        return PaymentRes.builder()
                .id(payment.getId())
                .gateway(payment.getGateway().name())
                .status(payment.getStatus().name())
                .amount(payment.getAmount())
                .gatewayRef(payment.getGatewayRef())
                .verifiedAt(payment.getVerifiedAt())
                .failureReason(payment.getFailureReason())
                .build();
    }

    @Transactional
    public void transferBooking(Long bookingId, com.uniora.ems.dto.req.TransferBookingReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Booking booking = EntityLookupUtil.findByIdOrThrow(bookingRepository, bookingId, "Booking");
        assertOwnsBooking(booking);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new com.uniora.shared_library.exception.BadRequestException("Only confirmed bookings can be transferred");
        }
        if (booking.getCheckedInAt() != null) {
            throw new com.uniora.shared_library.exception.BadRequestException("This ticket has already been checked in and cannot be transferred");
        }
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, booking.getEventId(), "Event");
        LocalDateTime eventStart = LocalDateTime.of(event.getStartDate(), event.getStartTime());
        if (LocalDateTime.now().plusHours(24).isAfter(eventStart)) {
            throw new com.uniora.shared_library.exception.BadRequestException("Bookings cannot be transferred within 24 hours of the event start time");
        }
        String previousEmail = booking.getContactEmail();
        String previousName = booking.getContactName();
        booking.setContactName(req.getNewName());
        booking.setContactEmail(req.getNewEmail());
        if (req.getNewPhone() != null) booking.setContactPhone(req.getNewPhone());
        bookingRepository.save(booking);

        notificationPublisher.publish(NotificationEvent.builder()
                .recipientEmail(previousEmail)
                .recipientName(previousName)
                .templateName(NotificationTemplateName.TICKET_TRANSFERRED)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "userName", previousName,
                        "bookingNumber", booking.getBookingNumber(),
                        "eventTitle", event.getTitle(),
                        "newName", req.getNewName()))
                .build());

        notificationPublisher.publish(NotificationEvent.builder()
                .recipientEmail(req.getNewEmail())
                .recipientName(req.getNewName())
                .templateName(NotificationTemplateName.TICKET_TRANSFERRED)
                .channels(Set.of(NotificationChannel.EMAIL))
                .variables(Map.of(
                        "userName", req.getNewName(),
                        "bookingNumber", booking.getBookingNumber(),
                        "eventTitle", event.getTitle(),
                        "newName", req.getNewName()))
                .build());
    }
}
