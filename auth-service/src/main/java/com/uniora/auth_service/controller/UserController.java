package com.uniora.auth_service.controller;

import com.uniora.auth_service.constants.ApiConstants;
import com.uniora.auth_service.dto.req.ProfileUpdateReq;
import com.uniora.auth_service.service.UserService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.User.USER_URL)
public class UserController extends BaseController {
    private final UserService userService;

    @GetMapping(ApiConstants.User.PROFILE)
    public ResponseEntity<GlobalApiRes<?>> getMyProfile(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        userService.getMyProfile(urn),
                        Message.SUCCESS, "Profile"));
    }

    @PatchMapping(ApiConstants.User.PROFILE)
    public ResponseEntity<GlobalApiRes<?>> updateProfile(@Valid @RequestBody GlobalApiReq<ProfileUpdateReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        userService.updateProfile(req.getData(), urn),
                        Message.UPDATE, "Profile"));
    }
}
