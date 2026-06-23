package com.uniora.ems.controller;

import com.uniora.ems.config.AuthenticatedStaff;
import com.uniora.ems.dto.req.RequestOtpReq;
import com.uniora.ems.dto.req.VerifyOtpReq;
import com.uniora.ems.service.StaffOtpService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/staff")
public class StaffLoginController extends BaseController {

    private final StaffOtpService staffOtpService;
    private final AuthenticatedStaff authenticatedStaff;

    @PostMapping("/login/request-otp")
    public ResponseEntity<GlobalApiRes<?>> requestOtp(@Valid @RequestBody GlobalApiReq<RequestOtpReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn, HttpServletRequest request) {
        return ResponseEntity.ok(
                successResponse(
                        staffOtpService.requestOtp(req.getData().getEmail(), clientIp(request), request.getHeader("User-Agent"), urn),
                        Message.SUCCESS, "OTP sent"));
    }

    @PostMapping("/login/verify-otp")
    public ResponseEntity<GlobalApiRes<?>> verifyOtp(@Valid @RequestBody GlobalApiReq<VerifyOtpReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn, HttpServletRequest request) {
        return ResponseEntity.ok(successResponse(
                staffOtpService.verifyOtp(req.getData().getEmail(), req.getData().getOtp(), clientIp(request), request.getHeader("User-Agent"), urn),
                Message.SUCCESS, "Login successful"));
    }

    @GetMapping("/me/events")
    public ResponseEntity<GlobalApiRes<?>> getMyAssignments(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        staffOtpService.getMyAssignments(authenticatedStaff.getStaffIdentityId(), urn),
                        Message.SUCCESS, "Assignments fetched"));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return forwarded != null ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }
}
