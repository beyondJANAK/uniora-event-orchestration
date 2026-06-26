package com.uniora.ems.service;

import com.uniora.ems.dto.req.PayoutAccountReq;
import com.uniora.ems.dto.res.BookingListRes;
import com.uniora.ems.dto.res.OrganizerRevenueSummaryRes;
import com.uniora.ems.dto.res.PayoutAccountRes;
import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Event;
import com.uniora.ems.entity.OrganizerPayoutAccount;
import com.uniora.ems.enums.BookingStatus;
import com.uniora.ems.enums.PayoutMethod;
import com.uniora.ems.repo.BookingRepository;
import com.uniora.ems.repo.EventRepository;
import com.uniora.ems.repo.OrganizerPayoutAccountRepository;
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
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizerRevenueService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final OrganizerPayoutAccountRepository payoutAccountRepository;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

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

    private void assertOwnership(Event event) {
        if (!event.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You do not have access to this event's bookings");
        }
    }
}
