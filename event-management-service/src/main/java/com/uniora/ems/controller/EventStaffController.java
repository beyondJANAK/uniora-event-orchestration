package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.EventStaffReq;
import com.uniora.ems.dto.req.RemoveStaffReq;
import com.uniora.ems.dto.req.SearchStaffUserReq;
import com.uniora.ems.dto.req.UpdateAssignmentDatesReq;
import com.uniora.ems.dto.req.UpdateAssignmentRoleReq;
import com.uniora.ems.service.EventStaffService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Staff.STAFF_URL)
public class EventStaffController extends BaseController {
    private final EventStaffService eventStaffService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> addStaff(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<EventStaffReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.addStaff(eventId, req.getData(), urn),
                        Message.SAVE, "Staff"));
    }

    @GetMapping
    public ResponseEntity<GlobalApiRes<?>> listStaff(@PathVariable Long eventId, @RequestParam(required = false) String role, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.listStaff(eventId, role, urn),
                        Message.SUCCESS, "Staff fetched"));
    }

    @GetMapping(ApiConstants.Staff.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getStaffDetail(@PathVariable Long eventId, @PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.getStaffDetail(eventId, id, urn),
                        Message.SUCCESS, "Staff fetched"));
    }

    @PatchMapping(ApiConstants.Staff.REMOVE)
    public ResponseEntity<GlobalApiRes<?>> removeStaff(@PathVariable Long eventId, @PathVariable Long id, @Valid @RequestBody GlobalApiReq<RemoveStaffReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.removeStaff(eventId, id, req.getData(), urn),
                        Message.UPDATE, "Staff removed"));
    }

    @PostMapping(ApiConstants.Staff.RESEND)
    public ResponseEntity<GlobalApiRes<?>> resendInvitation(@PathVariable Long eventId, @PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.resendInvitation(eventId, id, urn),
                        Message.SUCCESS, "Invitation resent"));
    }

    @PatchMapping(ApiConstants.Staff.UPDATE_DATES)
    public ResponseEntity<GlobalApiRes<?>> updateAssignmentDates(@PathVariable Long eventId, @PathVariable Long id, @RequestBody GlobalApiReq<UpdateAssignmentDatesReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.updateAssignmentDates(eventId, id, req.getData(), urn),
                        Message.UPDATE, "Assignment dates"));
    }

    @PatchMapping(ApiConstants.Staff.UPDATE_ROLE)
    public ResponseEntity<GlobalApiRes<?>> updateAssignmentRole(@PathVariable Long eventId, @PathVariable Long id, @Valid @RequestBody GlobalApiReq<UpdateAssignmentRoleReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.updateAssignmentRole(eventId, id, req.getData(), urn),
                        Message.UPDATE, "Assignment role"));
    }

    @PatchMapping(ApiConstants.Staff.TOGGLE_SCAN)
    public ResponseEntity<GlobalApiRes<?>> toggleScanPermission(@PathVariable Long eventId, @PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.toggleScanPermission(eventId, id, urn),
                        Message.UPDATE, "Scan permission updated"));
    }

    @PostMapping(ApiConstants.Staff.SEARCH_USER)
    public ResponseEntity<GlobalApiRes<?>> searchUser(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<SearchStaffUserReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.searchUser(eventId, req.getData(), urn),
                        Message.SUCCESS, "Search complete"));
    }
}
