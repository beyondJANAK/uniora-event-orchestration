package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.EventSearchReq;
import com.uniora.ems.service.PublicEventService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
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
@RequestMapping(ApiConstants.Event.EVENTS_URL)
public class PublicEventController extends BaseController {
    private final PublicEventService publicEventService;

    @PostMapping(ApiConstants.Event.SEARCH)
    public ResponseEntity<GlobalApiRes<?>> search(@RequestBody GlobalApiReq<EventSearchReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        publicEventService.search(req.getData(), urn),
                        Message.SUCCESS, "Events fetched"));
    }

    @GetMapping(ApiConstants.Event.PUBLIC_DETAIL)
    public ResponseEntity<GlobalApiRes<?>> getPublicDetail(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        publicEventService.getPublicDetail(id, urn),
                        Message.SUCCESS, "Event fetched"));
    }

    @GetMapping(ApiConstants.Event.FEATURED)
    public ResponseEntity<GlobalApiRes<?>> getFeatured(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        publicEventService.getFeatured(urn),
                        Message.SUCCESS, "Featured events fetched"));
    }

    @GetMapping(ApiConstants.Event.UPCOMING)
    public ResponseEntity<GlobalApiRes<?>> getUpcoming(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        publicEventService.getUpcoming(urn),
                        Message.SUCCESS, "Upcoming events fetched"));
    }
}
