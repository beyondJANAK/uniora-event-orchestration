package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.CurrencyReq;
import com.uniora.ems.dto.req.MasterDataReq;
import com.uniora.ems.service.MasterDataService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.AdminMaster.ADMIN_MASTER_URL)
public class AdminMasterDataController extends BaseController {
    private final MasterDataService masterDataService;

    // ---------- Event Type ----------

    @PostMapping(ApiConstants.AdminMaster.EVENT_TYPES)
    public ResponseEntity<GlobalApiRes<?>> saveEventType(@Valid @RequestBody GlobalApiReq<MasterDataReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.saveEventType(req.getData(), urn),
                        Message.SAVE, "Event type"));
    }

    @PatchMapping(ApiConstants.AdminMaster.EVENT_TYPES + ApiConstants.AdminMaster.TOGGLE)
    public ResponseEntity<GlobalApiRes<?>> toggleEventType(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.toggleEventType(id, urn),
                        Message.UPDATE, "Event type status"));
    }

    @GetMapping(ApiConstants.AdminMaster.EVENT_TYPES + ApiConstants.AdminMaster.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getEventType(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getEventTypeById(id, urn),
                        Message.SUCCESS, "Event type fetched"));
    }

    @PostMapping(ApiConstants.AdminMaster.EVENT_TYPES + ApiConstants.AdminMaster.LIST)
    public ResponseEntity<GlobalApiRes<?>> listEventTypes(@RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.listEventTypes(req.getData(), urn),
                        Message.SUCCESS, "Event types fetched"));
    }

    // ---------- Event Category ----------

    @PostMapping(ApiConstants.AdminMaster.EVENT_CATEGORIES)
    public ResponseEntity<GlobalApiRes<?>> saveEventCategory(@Valid @RequestBody GlobalApiReq<MasterDataReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.saveEventCategory(req.getData(), urn),
                        Message.SAVE, "Event category"));
    }

    @PatchMapping(ApiConstants.AdminMaster.EVENT_CATEGORIES + ApiConstants.AdminMaster.TOGGLE)
    public ResponseEntity<GlobalApiRes<?>> toggleEventCategory(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.toggleEventCategory(id, urn),
                        Message.UPDATE, "Event category status"));
    }

    @GetMapping(ApiConstants.AdminMaster.EVENT_CATEGORIES + ApiConstants.AdminMaster.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getEventCategory(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getEventCategoryById(id, urn),
                        Message.SUCCESS, "Event category fetched"));
    }

    @PostMapping(ApiConstants.AdminMaster.EVENT_CATEGORIES + ApiConstants.AdminMaster.LIST)
    public ResponseEntity<GlobalApiRes<?>> listEventCategories(@RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.listEventCategories(req.getData(), urn),
                        Message.SUCCESS, "Event categories fetched"));
    }

    // ---------- Venue Type ----------

    @PostMapping(ApiConstants.AdminMaster.VENUE_TYPES)
    public ResponseEntity<GlobalApiRes<?>> saveVenueType(@Valid @RequestBody GlobalApiReq<MasterDataReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.saveVenueType(req.getData(), urn),
                        Message.SAVE, "Venue type"));
    }

    @PatchMapping(ApiConstants.AdminMaster.VENUE_TYPES + ApiConstants.AdminMaster.TOGGLE)
    public ResponseEntity<GlobalApiRes<?>> toggleVenueType(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.toggleVenueType(id, urn),
                        Message.UPDATE, "Venue type status"));
    }

    @GetMapping(ApiConstants.AdminMaster.VENUE_TYPES + ApiConstants.AdminMaster.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getVenueType(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getVenueTypeById(id, urn),
                        Message.SUCCESS, "Venue type fetched"));
    }

    @PostMapping(ApiConstants.AdminMaster.VENUE_TYPES + ApiConstants.AdminMaster.LIST)
    public ResponseEntity<GlobalApiRes<?>> listVenueTypes(@RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.listVenueTypes(req.getData(), urn),
                        Message.SUCCESS, "Venue types fetched"));
    }

    // ---------- Seat Type ----------

    @PostMapping(ApiConstants.AdminMaster.SEAT_TYPES)
    public ResponseEntity<GlobalApiRes<?>> saveSeatType(@Valid @RequestBody GlobalApiReq<MasterDataReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.saveSeatType(req.getData(), urn),
                        Message.SAVE, "Seat type"));
    }

    @PatchMapping(ApiConstants.AdminMaster.SEAT_TYPES + ApiConstants.AdminMaster.TOGGLE)
    public ResponseEntity<GlobalApiRes<?>> toggleSeatType(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.toggleSeatType(id, urn),
                        Message.UPDATE, "Seat type status"));
    }

    @GetMapping(ApiConstants.AdminMaster.SEAT_TYPES + ApiConstants.AdminMaster.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getSeatType(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getSeatTypeById(id, urn),
                        Message.SUCCESS, "Seat type fetched"));
    }

    @PostMapping(ApiConstants.AdminMaster.SEAT_TYPES + ApiConstants.AdminMaster.LIST)
    public ResponseEntity<GlobalApiRes<?>> listSeatTypes(@RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.listSeatTypes(req.getData(), urn),
                        Message.SUCCESS, "Seat types fetched"));
    }

    // ---------- Ticket Category ----------

    @PostMapping(ApiConstants.AdminMaster.TICKET_CATEGORIES)
    public ResponseEntity<GlobalApiRes<?>> saveTicketCategory(@Valid @RequestBody GlobalApiReq<MasterDataReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.saveTicketCategory(req.getData(), urn),
                        Message.SAVE, "Ticket category"));
    }

    @PatchMapping(ApiConstants.AdminMaster.TICKET_CATEGORIES + ApiConstants.AdminMaster.TOGGLE)
    public ResponseEntity<GlobalApiRes<?>> toggleTicketCategory(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.toggleTicketCategory(id, urn),
                        Message.UPDATE, "Ticket category status"));
    }

    @GetMapping(ApiConstants.AdminMaster.TICKET_CATEGORIES + ApiConstants.AdminMaster.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getTicketCategory(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getTicketCategoryById(id, urn),
                        Message.SUCCESS, "Ticket category fetched"));
    }

    @PostMapping(ApiConstants.AdminMaster.TICKET_CATEGORIES + ApiConstants.AdminMaster.LIST)
    public ResponseEntity<GlobalApiRes<?>> listTicketCategories(@RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.listTicketCategories(req.getData(), urn),
                        Message.SUCCESS, "Ticket categories fetched"));
    }

    // ---------- Currency ----------

    @PostMapping(ApiConstants.AdminMaster.CURRENCIES)
    public ResponseEntity<GlobalApiRes<?>> saveCurrency(@Valid @RequestBody GlobalApiReq<CurrencyReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.saveCurrency(req.getData(), urn),
                        Message.SAVE, "Currency"));
    }

    @PatchMapping(ApiConstants.AdminMaster.CURRENCIES + ApiConstants.AdminMaster.TOGGLE)
    public ResponseEntity<GlobalApiRes<?>> toggleCurrency(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.toggleCurrency(id, urn),
                        Message.UPDATE, "Currency status"));
    }

    @GetMapping(ApiConstants.AdminMaster.CURRENCIES + ApiConstants.AdminMaster.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getCurrency(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.getCurrencyById(id, urn),
                        Message.SUCCESS, "Currency fetched"));
    }

    @PostMapping(ApiConstants.AdminMaster.CURRENCIES + ApiConstants.AdminMaster.LIST)
    public ResponseEntity<GlobalApiRes<?>> listCurrencies(@RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        masterDataService.listCurrencies(req.getData(), urn),
                        Message.SUCCESS, "Currencies fetched"));
    }
}
