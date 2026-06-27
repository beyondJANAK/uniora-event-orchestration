package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.AdminBookingFilterReq;
import com.uniora.ems.dto.req.PayoutAccountReq;
import com.uniora.ems.service.OrganizerRevenueService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class OrganizerRevenueController extends BaseController {
    private final OrganizerRevenueService organizerRevenueService;

    @GetMapping(ApiConstants.OrganizerRevenue.REVENUE_SUMMARY_URL)
    public ResponseEntity<GlobalApiRes<?>> getRevenueSummary(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(organizerRevenueService.getRevenueSummary(urn), Message.SUCCESS, "Revenue summary fetched"));
    }

    @PostMapping(ApiConstants.OrganizerRevenue.ALL_BOOKINGS_URL)
    public ResponseEntity<GlobalApiRes<?>> getAllBookings(@Valid @RequestBody GlobalApiReq<AdminBookingFilterReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(organizerRevenueService.getAllBookings(req.getData(), urn), Message.SUCCESS, "Bookings fetched"));
    }

    @GetMapping(ApiConstants.OrganizerRevenue.EVENT_BOOKINGS_URL)
    public ResponseEntity<GlobalApiRes<?>> getEventBookings(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(organizerRevenueService.getEventBookings(eventId, urn), Message.SUCCESS, "Bookings fetched"));
    }

    @GetMapping(ApiConstants.OrganizerRevenue.PAYOUT_ACCOUNT_URL)
    public ResponseEntity<GlobalApiRes<?>> getPayoutAccount(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(organizerRevenueService.getPayoutAccount(urn), Message.SUCCESS, "Payout account fetched"));
    }

    @PutMapping(ApiConstants.OrganizerRevenue.PAYOUT_ACCOUNT_URL)
    public ResponseEntity<GlobalApiRes<?>> savePayoutAccount(@Valid @RequestBody GlobalApiReq<PayoutAccountReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(organizerRevenueService.savePayoutAccount(req.getData(), urn), Message.UPDATE, "Payout account"));
    }

    @GetMapping(ApiConstants.OrganizerRevenue.PAYOUT_HISTORY_URL)
    public ResponseEntity<GlobalApiRes<?>> getPayoutHistory(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(organizerRevenueService.getPayoutHistory(urn), Message.SUCCESS, "Payout history fetched"));
    }
}
