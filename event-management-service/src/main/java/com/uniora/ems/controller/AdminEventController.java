package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.AdminEventFilterReq;
import com.uniora.ems.dto.req.ApproveEventReq;
import com.uniora.ems.dto.req.ForceStatusChangeReq;
import com.uniora.ems.service.AdminEventService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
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
@RequestMapping(ApiConstants.AdminEvent.ADMIN_EVENTS_URL)
public class AdminEventController extends BaseController {
    private final AdminEventService adminEventService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> listAllEvents(@RequestBody GlobalApiReq<AdminEventFilterReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminEventService.listAllEvents(req.getData(), urn),
                        Message.SUCCESS, "Events fetched"));
    }

    @GetMapping(ApiConstants.AdminEvent.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getFullDetail(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminEventService.getFullDetail(id, urn),
                        Message.SUCCESS, "Event fetched"));
    }

    @PatchMapping(ApiConstants.AdminEvent.FEATURE)
    public ResponseEntity<GlobalApiRes<?>> toggleFeatured(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminEventService.toggleFeatured(id, urn),
                        Message.UPDATE, "Event featured status"));
    }

    @PatchMapping(ApiConstants.AdminEvent.STATUS)
    public ResponseEntity<GlobalApiRes<?>> forceStatusChange(@PathVariable Long id, @Valid @RequestBody GlobalApiReq<ForceStatusChangeReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminEventService.forceStatusChange(id, req.getData(), urn),
                        Message.UPDATE, "Event status"));
    }

    @PostMapping(ApiConstants.AdminEvent.APPROVE)
    public ResponseEntity<GlobalApiRes<?>> approveEvent(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminEventService.approveEvent(id, urn),
                        Message.UPDATE, "Event approved"));
    }

    @PostMapping(ApiConstants.AdminEvent.REJECT)
    public ResponseEntity<GlobalApiRes<?>> rejectEvent(@PathVariable Long id, @Valid @RequestBody GlobalApiReq<ApproveEventReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminEventService.rejectEvent(id, req.getData(), urn),
                        Message.UPDATE, "Event rejected"));
    }
}
