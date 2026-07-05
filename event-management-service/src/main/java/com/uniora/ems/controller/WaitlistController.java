package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.service.WaitlistService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class WaitlistController extends BaseController {

    private final WaitlistService waitlistService;

    @PostMapping(ApiConstants.Waitlist.WAITLIST_URL)
    public ResponseEntity<GlobalApiRes<?>> join(@PathVariable Long eventId,
                                                @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(waitlistService.joinWaitlist(eventId, urn), Message.SAVE, "Joined waitlist"));
    }

    @DeleteMapping(ApiConstants.Waitlist.WAITLIST_URL)
    public ResponseEntity<GlobalApiRes<?>> leave(@PathVariable Long eventId,
                                                 @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        waitlistService.leaveWaitlist(eventId, urn);
        return ResponseEntity.ok(successResponse(null, Message.SUCCESS, "Left waitlist"));
    }

    @GetMapping(ApiConstants.Waitlist.WAITLIST_URL + ApiConstants.Waitlist.COUNT)
    public ResponseEntity<GlobalApiRes<?>> count(@PathVariable Long eventId,
                                                 @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(waitlistService.getWaitlistCount(eventId, urn), Message.SUCCESS, "Waitlist count"));
    }

    @GetMapping(ApiConstants.Waitlist.MY_WAITLIST_URL)
    public ResponseEntity<GlobalApiRes<?>> myEntries(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(waitlistService.getMyEntries(urn), Message.SUCCESS, "Waitlist entries fetched"));
    }
}
