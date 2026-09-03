package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.ChatHistoryReq;
import com.uniora.ems.service.EventChatService;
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
import org.springframework.web.bind.annotation.RestController;

// Organizer- and staff-facing endpoints for one event's chat room, mirroring the dual
// organizer/staff split already used by VolunteerTaskController. The actual chat traffic
// (sending/receiving messages) happens over the WebSocket at /ws/rooms/{eventId} - these
// endpoints only issue the connection ticket and serve history/unread-count/read-marker.
@RequiredArgsConstructor
@RestController
public class EventChatController extends BaseController {

    private final EventChatService eventChatService;

    // ── Organizer ──

    @PostMapping(ApiConstants.Room.ORGANIZER_ROOM_URL + ApiConstants.Room.WS_TICKET)
    public ResponseEntity<GlobalApiRes<?>> issueOrganizerTicket(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventChatService.issueOrganizerTicket(eventId, urn), Message.SUCCESS, "Chat ticket issued"));
    }

    @PostMapping(ApiConstants.Room.ORGANIZER_ROOM_URL + ApiConstants.Room.MESSAGES)
    public ResponseEntity<GlobalApiRes<?>> getOrganizerHistory(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<ChatHistoryReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventChatService.getHistoryAsOrganizer(eventId, req.getData(), urn), Message.SUCCESS, "Messages fetched"));
    }

    @GetMapping(ApiConstants.Room.ORGANIZER_ROOM_URL + ApiConstants.Room.UNREAD_COUNT)
    public ResponseEntity<GlobalApiRes<?>> getOrganizerUnreadCount(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventChatService.getUnreadCountAsOrganizer(eventId, urn), Message.SUCCESS, "Unread count fetched"));
    }

    @PostMapping(ApiConstants.Room.ORGANIZER_ROOM_URL + ApiConstants.Room.READ)
    public ResponseEntity<GlobalApiRes<?>> markOrganizerRead(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        eventChatService.markReadAsOrganizer(eventId, urn);
        return ResponseEntity.ok(successResponse(null, Message.SUCCESS, "Marked as read"));
    }

    @GetMapping(ApiConstants.Room.ORGANIZER_ROOM_URL + ApiConstants.Room.SEEN)
    public ResponseEntity<GlobalApiRes<?>> getOrganizerSeen(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventChatService.getSeenAsOrganizer(eventId, urn), Message.SUCCESS, "Seen state fetched"));
    }

    // ── Staff ──

    @PostMapping(ApiConstants.Room.STAFF_ROOM_URL + ApiConstants.Room.WS_TICKET)
    public ResponseEntity<GlobalApiRes<?>> issueStaffTicket(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventChatService.issueStaffTicket(eventId, urn), Message.SUCCESS, "Chat ticket issued"));
    }

    @PostMapping(ApiConstants.Room.STAFF_ROOM_URL + ApiConstants.Room.MESSAGES)
    public ResponseEntity<GlobalApiRes<?>> getStaffHistory(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<ChatHistoryReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventChatService.getHistoryAsStaff(eventId, req.getData(), urn), Message.SUCCESS, "Messages fetched"));
    }

    @GetMapping(ApiConstants.Room.STAFF_ROOM_URL + ApiConstants.Room.UNREAD_COUNT)
    public ResponseEntity<GlobalApiRes<?>> getStaffUnreadCount(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventChatService.getUnreadCountAsStaff(eventId, urn), Message.SUCCESS, "Unread count fetched"));
    }

    @PostMapping(ApiConstants.Room.STAFF_ROOM_URL + ApiConstants.Room.READ)
    public ResponseEntity<GlobalApiRes<?>> markStaffRead(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        eventChatService.markReadAsStaff(eventId, urn);
        return ResponseEntity.ok(successResponse(null, Message.SUCCESS, "Marked as read"));
    }

    @GetMapping(ApiConstants.Room.STAFF_ROOM_URL + ApiConstants.Room.SEEN)
    public ResponseEntity<GlobalApiRes<?>> getStaffSeen(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(eventChatService.getSeenAsStaff(eventId, urn), Message.SUCCESS, "Seen state fetched"));
    }
}
