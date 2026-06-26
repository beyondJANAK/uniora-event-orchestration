package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.AdminBookingFilterReq;
import com.uniora.ems.dto.req.MarkRefundedReq;
import com.uniora.ems.dto.req.PlatformSettingReq;
import com.uniora.ems.dto.req.RecordPayoutReq;
import com.uniora.ems.service.AdminBookingService;
import com.uniora.ems.service.PlatformSettingService;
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
public class AdminBookingController extends BaseController {
    private final AdminBookingService adminBookingService;
    private final PlatformSettingService platformSettingService;

    @PostMapping(ApiConstants.AdminBooking.ADMIN_BOOKINGS_URL)
    public ResponseEntity<GlobalApiRes<?>> listAllBookings(@RequestBody GlobalApiReq<AdminBookingFilterReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(adminBookingService.listAllBookings(req.getData(), urn), Message.SUCCESS, "Bookings fetched"));
    }

    @GetMapping(ApiConstants.AdminBooking.PLATFORM_SETTINGS_URL)
    public ResponseEntity<GlobalApiRes<?>> getPlatformSettings(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(platformSettingService.get(urn), Message.SUCCESS, "Platform settings fetched"));
    }

    @PutMapping(ApiConstants.AdminBooking.PLATFORM_SETTINGS_URL)
    public ResponseEntity<GlobalApiRes<?>> updatePlatformSettings(@Valid @RequestBody GlobalApiReq<PlatformSettingReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(platformSettingService.update(req.getData(), urn), Message.UPDATE, "Platform settings"));
    }

    @GetMapping(ApiConstants.AdminBooking.ORGANIZER_EARNINGS_URL)
    public ResponseEntity<GlobalApiRes<?>> getOrganizerEarnings(@PathVariable Long organizerId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(adminBookingService.getOrganizerEarnings(organizerId, urn), Message.SUCCESS, "Organizer earnings fetched"));
    }

    @PostMapping(ApiConstants.AdminBooking.ORGANIZER_PAYOUTS_URL)
    public ResponseEntity<GlobalApiRes<?>> recordPayout(@PathVariable Long organizerId, @RequestBody GlobalApiReq<RecordPayoutReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(adminBookingService.recordPayout(organizerId, req.getData(), urn), Message.SAVE, "Payout"));
    }

    @PostMapping(ApiConstants.AdminBooking.ADMIN_BOOKING_REFUND)
    public ResponseEntity<GlobalApiRes<?>> markRefunded(@PathVariable Long id, @RequestBody(required = false) GlobalApiReq<MarkRefundedReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(adminBookingService.markRefunded(id, req != null ? req.getData() : null, urn), Message.UPDATE, "Booking refunded"));
    }
}
