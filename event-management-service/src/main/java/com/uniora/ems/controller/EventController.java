package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.CancelEventReq;
import com.uniora.ems.dto.req.EventReq;
import com.uniora.ems.dto.req.MyEventsFilterReq;
import com.uniora.ems.service.EventService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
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
@RequestMapping(ApiConstants.Event.EVENTS_URL)
public class EventController extends BaseController {
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> saveEvent(@Valid @RequestBody GlobalApiReq<EventReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventService.saveEvent(req.getData(), urn),
                        Message.SAVE, "Event"));
    }

    @GetMapping(ApiConstants.Event.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getEvent(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventService.getEventById(id, urn),
                        Message.SUCCESS, "Event fetched"));
    }

    @DeleteMapping(ApiConstants.Event.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> deleteEvent(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventService.deleteEvent(id, urn),
                        Message.DELETED, "Event"));
    }

    @PostMapping(ApiConstants.Event.MY_EVENTS)
    public ResponseEntity<GlobalApiRes<?>> getMyEvents(@RequestBody GlobalApiReq<MyEventsFilterReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventService.getMyEvents(req.getData(), urn),
                        Message.SUCCESS, "Events fetched"));
    }

    @PostMapping(ApiConstants.Event.PUBLISH)
    public ResponseEntity<GlobalApiRes<?>> publishEvent(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventService.submitForApproval(id, urn),
                        Message.UPDATE, "Event submitted for approval"));
    }

    @PostMapping(ApiConstants.Event.CANCEL)
    public ResponseEntity<GlobalApiRes<?>> cancelEvent(@PathVariable Long id, @Valid @RequestBody GlobalApiReq<CancelEventReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventService.cancelEvent(id, req.getData(), urn),
                        Message.UPDATE, "Event cancelled"));
    }

    @PostMapping(ApiConstants.Event.CLONE)
    public ResponseEntity<GlobalApiRes<?>> cloneEvent(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventService.cloneEvent(id, urn), Message.SAVE, "Event cloned successfully"));
    }
}
