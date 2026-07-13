package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.CancelBookingReq;
import com.uniora.ems.dto.req.CreateBookingReq;
import com.uniora.ems.dto.req.InitiatePaymentReq;
import com.uniora.ems.dto.req.TransferBookingReq;
import com.uniora.ems.service.BookingService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Booking.BOOKINGS_URL)
public class BookingController extends BaseController {
    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> create(@Valid @RequestBody GlobalApiReq<CreateBookingReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(bookingService.createBooking(req.getData(), urn), Message.SAVE, "Booking"));
    }

    @PostMapping(ApiConstants.Booking.INITIATE_PAYMENT)
    public ResponseEntity<GlobalApiRes<?>> initiatePayment(@PathVariable Long id, @Valid @RequestBody GlobalApiReq<InitiatePaymentReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(bookingService.initiatePayment(id, req.getData(), urn), Message.SUCCESS, "Payment initiated"));
    }

    @GetMapping(ApiConstants.Booking.MY)
    public ResponseEntity<GlobalApiRes<?>> getMyBookings(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(bookingService.getMyBookings(urn), Message.SUCCESS, "Bookings fetched"));
    }

    @GetMapping(ApiConstants.Booking.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getById(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(bookingService.getBookingDetail(id, urn), Message.SUCCESS, "Booking fetched"));
    }

    @GetMapping(ApiConstants.Booking.RECEIPT)
    public ResponseEntity<GlobalApiRes<?>> getReceipt(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(bookingService.getReceipt(id, urn), Message.SUCCESS, "Receipt fetched"));
    }

    @PostMapping(ApiConstants.Booking.CANCEL)
    public ResponseEntity<GlobalApiRes<?>> cancel(@PathVariable Long id, @RequestBody(required = false) GlobalApiReq<CancelBookingReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        bookingService.cancelBooking(id, req != null ? req.getData() : null, urn);
        return ResponseEntity.ok(successResponse(null, Message.SUCCESS, "Booking cancelled"));
    }

    @PostMapping(ApiConstants.Booking.TRANSFER)
    public ResponseEntity<GlobalApiRes<?>> transfer(@PathVariable Long id, @Valid @RequestBody GlobalApiReq<TransferBookingReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        bookingService.transferBooking(id, req.getData(), urn);
        return ResponseEntity.ok(successResponse(null, Message.SUCCESS, "Booking transferred successfully"));
    }
}
