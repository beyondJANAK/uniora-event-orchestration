package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.VenueReq;
import com.uniora.ems.service.VenueService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Venue.VENUES_URL)
public class VenueController extends BaseController {
    private final VenueService venueService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> saveVenue(@Valid @RequestBody GlobalApiReq<VenueReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        venueService.saveVenue(req.getData(), urn),
                        Message.SAVE, "Venue"));
    }

    @DeleteMapping(ApiConstants.Venue.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> deleteVenue(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        venueService.deleteVenue(id, urn),
                        Message.DELETED, "Venue"));
    }

    @GetMapping(ApiConstants.Venue.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getVenue(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        venueService.getVenueById(id, urn),
                        Message.SUCCESS, "Venue fetched"));
    }

    @PostMapping(ApiConstants.Venue.MY_VENUES)
    public ResponseEntity<GlobalApiRes<?>> getMyVenues(@RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        venueService.getMyVenues(req.getData(), urn),
                        Message.SUCCESS, "Venues fetched"));
    }

    @PostMapping(ApiConstants.Venue.SEARCH)
    public ResponseEntity<GlobalApiRes<?>> searchVenues(@RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        venueService.searchVenues(req.getData(), urn),
                        Message.SUCCESS, "Venues fetched"));
    }
}
