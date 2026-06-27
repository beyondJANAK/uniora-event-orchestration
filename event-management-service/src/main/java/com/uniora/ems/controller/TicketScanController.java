package com.uniora.ems.controller;

import com.uniora.ems.config.AuthenticatedStaff;
import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.dto.req.ScanTicketReq;
import com.uniora.ems.service.TicketScanService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class TicketScanController extends BaseController {

    private final TicketScanService ticketScanService;
    private final AuthenticatedStaff authenticatedStaff;

    @PostMapping(ApiConstants.Checkin.SCAN_URL)
    public ResponseEntity<GlobalApiRes<?>> scan(
            @PathVariable Long eventId,
            @Valid @RequestBody GlobalApiReq<ScanTicketReq> req,
            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(
                ticketScanService.scan(eventId, authenticatedStaff.getStaffIdentityId(), req.getData(), urn),
                Message.SUCCESS, "Ticket scanned"));
    }
}
