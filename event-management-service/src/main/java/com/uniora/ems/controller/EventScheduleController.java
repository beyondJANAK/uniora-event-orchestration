package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.EventScheduleReq;
import com.uniora.ems.service.EventScheduleService;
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
@RequestMapping(ApiConstants.Schedule.SCHEDULE_URL)
public class EventScheduleController extends BaseController {
    private final EventScheduleService eventScheduleService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> saveSchedule(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<EventScheduleReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventScheduleService.saveSchedule(eventId, req.getData(), urn),
                        Message.SAVE, "Schedule"));
    }

    @DeleteMapping(ApiConstants.Schedule.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> deleteSchedule(@PathVariable Long eventId, @PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventScheduleService.deleteSchedule(eventId, id, urn),
                        Message.DELETED, "Schedule"));
    }

    @GetMapping
    public ResponseEntity<GlobalApiRes<?>> listSchedule(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventScheduleService.listSchedule(eventId, urn),
                        Message.SUCCESS, "Schedule fetched"));
    }
}
