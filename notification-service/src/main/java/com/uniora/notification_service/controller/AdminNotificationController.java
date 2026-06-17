package com.uniora.notification_service.controller;

import com.uniora.notification_service.constants.ApiConstants;
import com.uniora.notification_service.dto.req.NotificationFilterReq;
import com.uniora.notification_service.dto.req.SendNotificationReq;
import com.uniora.notification_service.service.NotificationService;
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

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.Admin.ADMIN_URL)
public class AdminNotificationController extends BaseController {
    private final NotificationService notificationService;

    @PostMapping(ApiConstants.Admin.PAGE)
    public ResponseEntity<GlobalApiRes<?>> getAllNotificationLogs(@Valid @RequestBody GlobalApiReq<NotificationFilterReq> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        notificationService.getAllNotificationLogs(req.getData(), urn),
                        Message.SUCCESS, "Notification logs"));
    }

    @PostMapping(ApiConstants.Admin.SEND)
    public ResponseEntity<GlobalApiRes<?>> sendManualNotification(@Valid @RequestBody GlobalApiReq<SendNotificationReq> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        notificationService.sendManualNotification(req.getData(), urn),
                        Message.MAIL_SENT, "Notification"));
    }
}
