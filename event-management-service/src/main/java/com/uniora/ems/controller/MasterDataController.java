package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.service.MasterDataService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Master.MASTER_URL)
public class MasterDataController extends BaseController {
    private final MasterDataService masterDataService;

    @GetMapping(ApiConstants.Master.EVENT_TYPES)
    public ResponseEntity<GlobalApiRes<?>> getEventTypes(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getActiveEventTypes(urn),
                        Message.SUCCESS, "Event types fetched"));
    }

    @GetMapping(ApiConstants.Master.EVENT_CATEGORIES)
    public ResponseEntity<GlobalApiRes<?>> getEventCategories(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getActiveEventCategories(urn),
                        Message.SUCCESS, "Event categories fetched"));
    }

    @GetMapping(ApiConstants.Master.VENUE_TYPES)
    public ResponseEntity<GlobalApiRes<?>> getVenueTypes(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getActiveVenueTypes(urn),
                        Message.SUCCESS, "Venue types fetched"));
    }

    @GetMapping(ApiConstants.Master.SEAT_TYPES)
    public ResponseEntity<GlobalApiRes<?>> getSeatTypes(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getActiveSeatTypes(urn),
                        Message.SUCCESS, "Seat types fetched"));
    }

    @GetMapping(ApiConstants.Master.TICKET_CATEGORIES)
    public ResponseEntity<GlobalApiRes<?>> getTicketCategories(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getActiveTicketCategories(urn),
                        Message.SUCCESS, "Ticket categories fetched"));
    }

    @GetMapping(ApiConstants.Master.CURRENCIES)
    public ResponseEntity<GlobalApiRes<?>> getCurrencies(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getActiveCurrencies(urn),
                        Message.SUCCESS, "Currencies fetched"));
    }
}
