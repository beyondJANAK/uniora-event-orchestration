package com.uniora.notification_service.controller;

import com.uniora.notification_service.constants.ApiConstants;
import com.uniora.notification_service.dto.req.NotificationFilterReq;
import com.uniora.notification_service.service.NotificationService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.req.IDRequest;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
