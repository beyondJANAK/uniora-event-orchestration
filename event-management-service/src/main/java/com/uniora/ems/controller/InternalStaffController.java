package com.uniora.ems.controller;

import com.uniora.ems.service.EventStaffService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

// Service-to-service only: no Uniora auth token expected, matches auth-service's InternalController
// convention (see AuthServiceClient/NotificationService callers of /api/v1/internal/**) - no URN
// header required since MonoWebClient.doGet(ParameterizedTypeReference, uri) sends none.
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/internal")
public class InternalStaffController extends BaseController {
    private final EventStaffService eventStaffService;

    @GetMapping("/events/{eventId}/staff")
    public ResponseEntity<GlobalApiRes<?>> listActiveStaff(@PathVariable Long eventId) {
        return ResponseEntity.ok(
                successResponse(
                        eventStaffService.listActiveStaffForNotification(eventId, "internal-" + UUID.randomUUID()),
                        Message.SUCCESS, "Staff fetched"));
    }
}
