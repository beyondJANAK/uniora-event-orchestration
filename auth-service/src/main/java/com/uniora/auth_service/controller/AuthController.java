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
    public ResponseEntity<GlobalApiRes<AuthRes>> login(@Valid @RequestBody GlobalApiReq<AuthReq> request) {
        return ResponseEntity.ok(successResponse(
                authService.authenticate(request.getData()), Message.SUCCESS, "Authenticated"));
    }

    @PostMapping(ApiConstants.Auth.REGISTER)
    public ResponseEntity<GlobalApiRes<Long>> register(@Valid @RequestBody GlobalApiReq<RegisterReq> request) {
        return ResponseEntity.ok(successResponse(
                authService.register(request.getData()), Message.SAVE, "User"));
    }

    @PostMapping(ApiConstants.Auth.REFRESH_TOKEN)
    public ResponseEntity<GlobalApiRes<AuthRes>> refreshToken(@Valid @RequestBody GlobalApiReq<RefreshTokenReq> request) {
        return ResponseEntity.ok(successResponse(
                authService.getTokenByRefreshToken(request.getData()), Message.SUCCESS, "Token refreshed"));
    }

    @PostMapping(ApiConstants.Auth.LOGOUT)
    public ResponseEntity<GlobalApiRes<String>> logout(@RequestHeader(value = "Authorization", required = false) String authHeader, @RequestBody(required = false) LogoutReq request) {
        authService.logout(authHeader, request);
        return ResponseEntity.ok(successResponse(
                "Logged out successfully. Please login again.", Message.SUCCESS, "Logout"));
    }

    @PostMapping(ApiConstants.Auth.CHANGE_PASSWORD)
    public ResponseEntity<GlobalApiRes<Boolean>> changePassword(@Valid @RequestBody GlobalApiReq<ChangePasswordReq> request) {
        return ResponseEntity.ok(successResponse(
                authService.changePassword(request.getData()), Message.SUCCESS, "Password changed"));
    }
}
