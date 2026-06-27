package com.uniora.ems.service;

import com.uniora.ems.dto.req.AdminBookingFilterReq;
import com.uniora.ems.dto.req.PayoutAccountReq;
import com.uniora.ems.dto.res.BookingListRes;
import com.uniora.ems.dto.res.OrganizerRevenueSummaryRes;
import com.uniora.ems.dto.res.PayoutAccountRes;
import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.OrganizerPayoutAccount;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.ems.enums.PayoutMethod;
import com.uniora.ems.dto.res.PayoutRes;
import com.uniora.ems.entity.Payout;
import com.uniora.ems.repo.BookingRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.OrganizerPayoutAccountRepository;
import com.uniora.ems.repo.PayoutRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;

@Service
@RequiredArgsConstructor
public class OrganizerRevenueService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final OrganizerPayoutAccountRepository payoutAccountRepository;
    private final PayoutRepository payoutRepository;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    public PaginatedRes<BookingListRes> getAllBookings(AdminBookingFilterReq filter, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = authenticatedUser.getId();
        List<Event> events = eventRepository.findByOrganizerId(organizerId);
        if (events.isEmpty()) {
            Pageable pageable = filter.getPageable();
            Page<BookingListRes> empty = new PageImpl<>(List.of(), pageable, 0);
            return PaginatedResHandler.getPaginatedDataV1(empty);
        }

        Map<Long, String> titleMap = events.stream().collect(Collectors.toMap(Event::getId, Event::getTitle));
        List<Long> eventIds = new ArrayList<>(titleMap.keySet());

        List<Booking> bookings = (filter.getStatus() != null && !filter.getStatus().isBlank())
                ? bookingRepository.findByEventIdIn(eventIds).stream()
                    .filter(b -> b.getStatus().name().equals(filter.getStatus()))
                    .collect(Collectors.toList())
                : new ArrayList<>(bookingRepository.findByEventIdIn(eventIds));

        String search = filter.getSearchValue().toLowerCase();
        if (!search.isBlank()) {
            bookings = bookings.stream().filter(b ->
                (b.getBookingNumber() != null && b.getBookingNumber().toLowerCase().contains(search)) ||
                (b.getContactName() != null && b.getContactName().toLowerCase().contains(search)) ||
                (titleMap.get(b.getEventId()) != null && titleMap.get(b.getEventId()).toLowerCase().contains(search))
            ).collect(Collectors.toList());
        }

        bookings.sort((a, b) -> b.getId().compareTo(a.getId()));

        Pageable pageable = filter.getPageable();
        int from = (int) pageable.getOffset();
        int to = Math.min(from + pageable.getPageSize(), bookings.size());
        List<BookingListRes> pageContent = (from >= bookings.size() ? List.<Booking>of() : bookings.subList(from, to))
                .stream()
                .map(b -> toBookingListRes(b, titleMap))
                .toList();

        Page<BookingListRes> page = new PageImpl<>(pageContent, pageable, bookings.size());
        return PaginatedResHandler.getPaginatedDataV1(page);
    }

    public List<BookingListRes> getEventBookings(Long eventId, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, eventId, "Event");
        assertOwnership(event);
        return bookingRepository.findByEventId(eventId).stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .map(b -> BookingListRes.builder()
                        .id(b.getId())
                        .bookingNumber(b.getBookingNumber())
                        .eventId(b.getEventId())
                        .eventTitle(event.getTitle())
                        .contactName(b.getContactName())
                        .contactEmail(b.getContactEmail())
                        .totalAmount(b.getTotalAmount())
                        .status(b.getStatus().name())
                        .createdDate(b.getCreatedDate())
                        .build())
                .toList();
    }

    public OrganizerRevenueSummaryRes getRevenueSummary(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = authenticatedUser.getId();
        List<Long> eventIds = eventRepository.findByOrganizerId(organizerId).stream().map(Event::getId).toList();
        List<Booking> confirmed = eventIds.isEmpty() ? List.of() : bookingRepository.findByEventIdIn(eventIds).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .toList();

        BigDecimal gross = confirmed.stream().map(Booking::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal fee = confirmed.stream().map(Booking::getPlatformFeeAmount).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal net = confirmed.stream().map(Booking::getOrganizerNetAmount).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pending = confirmed.stream().filter(b -> b.getPayoutId() == null).map(Booking::getOrganizerNetAmount).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidOut = net.subtract(pending);

        return OrganizerRevenueSummaryRes.builder()
                .grossRevenue(gross)
                .totalPlatformFee(fee)
                .netEarnings(net)
                .pendingPayoutAmount(pending)
                .paidOutAmount(paidOut)
                .confirmedBookingCount(confirmed.size())
                .build();
    }

    public PayoutAccountRes getPayoutAccount(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        OrganizerPayoutAccount account = payoutAccountRepository.findByOrganizerId(authenticatedUser.getId()).orElse(null);
        if (account == null) {
            return PayoutAccountRes.builder().organizerId(authenticatedUser.getId()).build();
        }
        return toRes(account);
    }

    @Transactional
    public PayoutAccountRes savePayoutAccount(PayoutAccountReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = authenticatedUser.getId();
        OrganizerPayoutAccount account = payoutAccountRepository.findByOrganizerId(organizerId)
                .orElseGet(() -> OrganizerPayoutAccount.builder().organizerId(organizerId).build());
        account.setPayoutMethod(PayoutMethod.valueOf(req.getPayoutMethod().toUpperCase()));
        account.setBankName(req.getBankName());
        account.setAccountHolderName(req.getAccountHolderName());
        account.setAccountNumber(req.getAccountNumber());
        account.setWalletId(req.getWalletId());
        return toRes(payoutAccountRepository.save(account));
    }

    private PayoutAccountRes toRes(OrganizerPayoutAccount account) {
        return PayoutAccountRes.builder()
                .organizerId(account.getOrganizerId())
                .payoutMethod(account.getPayoutMethod() != null ? account.getPayoutMethod().name() : null)
                .bankName(account.getBankName())
                .accountHolderName(account.getAccountHolderName())
                .accountNumber(account.getAccountNumber())
                .walletId(account.getWalletId())
                .build();
    }

    public List<PayoutRes> getPayoutHistory(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Long organizerId = authenticatedUser.getId();
        return payoutRepository.findByOrganizerIdOrderByPaidAtDesc(organizerId).stream()
                .map(p -> PayoutRes.builder()
                        .id(p.getId())
                        .amount(p.getAmount())
                        .bookingCount(p.getBookingCount())
                        .note(p.getNote())
                        .paidAt(p.getPaidAt())
                        .build())
                .toList();
    }

    private BookingListRes toBookingListRes(Booking b, Map<Long, String> titleMap) {
        return BookingListRes.builder()
                .id(b.getId())
                .bookingNumber(b.getBookingNumber())
                .eventId(b.getEventId())
                .eventTitle(titleMap.getOrDefault(b.getEventId(), null))
                .contactName(b.getContactName())
                .contactEmail(b.getContactEmail())
                .totalAmount(b.getTotalAmount())
                .status(b.getStatus().name())
                .createdDate(b.getCreatedDate())
                .cancelledAt(b.getCancelledAt())
                .cancelledReason(b.getCancelledReason())
                .refundedAt(b.getRefundedAt())
                .refundNote(b.getRefundNote())
                .build();
    }

    private void assertOwnership(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You do not have access to this event's bookings");
        }
    }
}
