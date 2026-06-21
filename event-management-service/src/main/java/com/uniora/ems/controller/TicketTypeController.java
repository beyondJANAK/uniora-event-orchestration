package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.TicketTypeReq;
import com.uniora.ems.service.TicketTypeService;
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
@RequestMapping(ApiConstants.Ticket.TICKETS_URL)
public class TicketTypeController extends BaseController {
    private final TicketTypeService ticketTypeService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> saveTicketType(@PathVariable Long eventId, @Valid @RequestBody GlobalApiReq<TicketTypeReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        ticketTypeService.saveTicketType(eventId, req.getData(), urn),
                        Message.SAVE, "Ticket type"));
    }

    @PatchMapping(ApiConstants.Ticket.TOGGLE)
    public ResponseEntity<GlobalApiRes<?>> toggleTicketType(@PathVariable Long eventId, @PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        ticketTypeService.toggleTicketType(eventId, id, urn),
                        Message.UPDATE, "Ticket type status"));
    }

    @GetMapping
    public ResponseEntity<GlobalApiRes<?>> listTicketTypes(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        ticketTypeService.listTicketTypes(eventId, urn),
                        Message.SUCCESS, "Ticket types fetched"));
    }

    @GetMapping(ApiConstants.Ticket.SUMMARY)
    public ResponseEntity<GlobalApiRes<?>> getSummary(@PathVariable Long eventId, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        ticketTypeService.getSummary(eventId, urn),
                        Message.SUCCESS, "Ticket summary fetched"));
    }
}
