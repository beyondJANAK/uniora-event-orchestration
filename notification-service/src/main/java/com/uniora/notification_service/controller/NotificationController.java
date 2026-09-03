package com.uniora.notification_service.controller;

import com.uniora.notification_service.constants.ApiConstants;
import com.uniora.notification_service.dto.req.NotificationFilterReq;
import com.uniora.notification_service.service.NotificationService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.config.security.jwt.JwtService;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.req.IDRequest;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.Notification.NOTIFICATION_URL)
public class NotificationController extends BaseController {
    private final NotificationService notificationService;

    @PostMapping(ApiConstants.Notification.PAGE)
    public ResponseEntity<GlobalApiRes<?>> getMyNotifications(@Valid @RequestBody GlobalApiReq<NotificationFilterReq> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        notificationService.getMyNotifications(req.getData(), urn),
                        Message.SUCCESS, "Notifications"));
    }

    @PatchMapping(ApiConstants.Notification.MARK_READ)
    public ResponseEntity<GlobalApiRes<?>> markAsRead(@Valid @RequestBody GlobalApiReq<IDRequest> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        notificationService.markAsRead(req.getData().getId(), urn),
                        Message.SUCCESS, "Notification marked as read"));
    }

    @PatchMapping(ApiConstants.Notification.READ_ALL)
    public ResponseEntity<GlobalApiRes<?>> markAllAsRead(@RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        notificationService.markAllAsRead(urn),
                        Message.SUCCESS, "All notifications marked as read"));
    }
}

/**
 * Event staff (volunteer/gatekeeper/manager) have no auth-service account, so they can't use the
 * userId-scoped {@code /api/v1/notifications/**} endpoints above. They carry their own "staff"
 * session JWT (see event-management-service's StaffAuthInterceptor) which the shared JwtAuthFilter
 * deliberately never processes - {@code /api/v1/staff/**} is whitelisted from that gate for every
 * service (GlobalAppConstants.WHITELISTED_URLS), so this controller validates the staff token
 * itself, the same way StaffAuthInterceptor does in event-management-service.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.StaffNotification.STAFF_NOTIFICATION_URL)
class StaffNotificationController extends BaseController {
    private final NotificationService notificationService;
    private final JwtService jwtService;

    private String resolveStaffEmail(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing staff session token.");
        }
        String token = authHeader.substring(7);
        if (jwtService.isTokenBlacklisted(token)) {
            throw new UnauthorizedException("Staff session has been revoked.");
        }
        if (jwtService.isTokenExpired(token)) {
            throw new UnauthorizedException("Staff session has expired.");
        }
        Claims claims = jwtService.validateToken(token);
        if (!"staff".equals(claims.get("type", String.class))) {
            throw new AccessDeniedException("This endpoint requires a staff session.");
        }
        return claims.getSubject();
    }

    @PostMapping(ApiConstants.StaffNotification.PAGE)
    public ResponseEntity<GlobalApiRes<?>> getMyNotifications(
            @Valid @RequestBody GlobalApiReq<NotificationFilterReq> req,
            @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn,
            HttpServletRequest request) {
        return ResponseEntity.ok(
                successResponse(
                        notificationService.getMyStaffNotifications(resolveStaffEmail(request), req.getData(), urn),
                        Message.SUCCESS, "Notifications"));
    }

    @PatchMapping(ApiConstants.StaffNotification.MARK_READ)
    public ResponseEntity<GlobalApiRes<?>> markAsRead(
            @Valid @RequestBody GlobalApiReq<IDRequest> req,
            @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn,
            HttpServletRequest request) {
        return ResponseEntity.ok(
                successResponse(
                        notificationService.markStaffAsRead(resolveStaffEmail(request), req.getData().getId(), urn),
                        Message.SUCCESS, "Notification marked as read"));
    }

    @PatchMapping(ApiConstants.StaffNotification.READ_ALL)
    public ResponseEntity<GlobalApiRes<?>> markAllAsRead(
            @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn,
            HttpServletRequest request) {
        return ResponseEntity.ok(
                successResponse(
                        notificationService.markAllStaffAsRead(resolveStaffEmail(request), urn),
                        Message.SUCCESS, "All notifications marked as read"));
    }
}
