package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.service.StaffAccessService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.StaffAccess.STAFF_ACCESS_URL)
public class StaffAccessController extends BaseController {
    private final StaffAccessService staffAccessService;

    @GetMapping
    public ResponseEntity<GlobalApiRes<?>> validate(@RequestParam String token, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        staffAccessService.validateToken(token, urn),
                        Message.SUCCESS, "Invitation details"));
    }

    @PostMapping(ApiConstants.StaffAccess.ACCEPT)
    public ResponseEntity<GlobalApiRes<?>> accept(@RequestParam String token, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        staffAccessService.accept(token, urn),
                        Message.UPDATE, "Invitation accepted"));
    }

    @PostMapping(ApiConstants.StaffAccess.DECLINE)
    public ResponseEntity<GlobalApiRes<?>> decline(@RequestParam String token, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        staffAccessService.decline(token, urn),
                        Message.UPDATE, "Invitation declined"));
    }
}
