package com.uniora.auth_service.controller;

import com.uniora.auth_service.constants.ApiConstants;
import com.uniora.auth_service.dto.req.AuthReq;
import com.uniora.auth_service.dto.req.ChangePasswordReq;
import com.uniora.auth_service.dto.req.LogoutReq;
import com.uniora.auth_service.dto.req.RefreshTokenReq;
import com.uniora.auth_service.dto.req.RegisterReq;
import com.uniora.auth_service.dto.res.AuthRes;
import com.uniora.auth_service.service.AuthService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.API_VERSION)
public class AuthController extends BaseController {
    private final AuthService authService;

    @PostMapping(ApiConstants.Auth.LOGIN)
    public ResponseEntity<GlobalApiRes<AuthRes>> login(@Valid @RequestBody GlobalApiReq<AuthReq> request, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        authService.authenticate(request.getData(), urn),
                        Message.SUCCESS, "Authenticated"));
    }

    @PostMapping(ApiConstants.Auth.REGISTER)
    public ResponseEntity<GlobalApiRes<Long>> register(@Valid @RequestBody GlobalApiReq<RegisterReq> request, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        authService.register(request.getData(), urn),
                        Message.SAVE, "User"));
    }

    @PostMapping(ApiConstants.Auth.REFRESH_TOKEN)
    public ResponseEntity<GlobalApiRes<AuthRes>> refreshToken(@Valid @RequestBody GlobalApiReq<RefreshTokenReq> request, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        authService.getTokenByRefreshToken(request.getData(), urn),
                        Message.SUCCESS, "Token refreshed"));
    }

    @PostMapping(ApiConstants.Auth.LOGOUT)
    public ResponseEntity<GlobalApiRes<?>> logout(@RequestBody(required = false) LogoutReq request, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        authService.logout(request, urn),
                        Message.SUCCESS, "Logout"));
    }

    @PostMapping(ApiConstants.Auth.CHANGE_PASSWORD)
    public ResponseEntity<GlobalApiRes<Boolean>> changePassword(@Valid @RequestBody GlobalApiReq<ChangePasswordReq> request, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        authService.changePassword(request.getData(), urn),
                        Message.SUCCESS, "Password changed"));
    }
}
