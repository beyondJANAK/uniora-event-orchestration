package com.uniora.notification_service.controller;

import com.uniora.notification_service.constants.ApiConstants;
import com.uniora.notification_service.dto.req.EmailPreviewReq;
import com.uniora.notification_service.dto.req.NotificationTemplateFilterReq;
import com.uniora.notification_service.dto.req.NotificationTemplateReq;
import com.uniora.notification_service.service.NotificationTemplateService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.req.IDRequest;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.Template.TEMPLATE_URL)
public class NotificationTemplateController extends BaseController {
    private final NotificationTemplateService templateService;

    @PostMapping
    public ResponseEntity<GlobalApiRes<?>> createTemplate(@Valid @RequestBody GlobalApiReq<NotificationTemplateReq> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        templateService.createTemplate(req.getData(), urn),
                        Message.SAVE, "Template"));
    }

    @PostMapping(ApiConstants.Template.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getTemplateById(@Valid @RequestBody GlobalApiReq<IDRequest> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        templateService.getTemplateById(req.getData().getId(), urn),
                        Message.SUCCESS, "Template"));
    }

    @GetMapping(ApiConstants.Template.DROPDOWN)
    public ResponseEntity<GlobalApiRes<?>> getTemplateDropdown(@RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        templateService.getActiveTemplateDropdown(urn),
                        Message.SUCCESS, "Template dropdown"));
    }

    @PostMapping(ApiConstants.Template.PREVIEW)
    public ResponseEntity<GlobalApiRes<?>> previewEmail(@Valid @RequestBody GlobalApiReq<EmailPreviewReq> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        templateService.previewEmail(req.getData().getBody(), urn),
                        Message.SUCCESS, "Email preview"));
    }

    @PostMapping(ApiConstants.Template.PAGE)
    public ResponseEntity<GlobalApiRes<?>> getTemplates(@Valid @RequestBody GlobalApiReq<NotificationTemplateFilterReq> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        templateService.getTemplates(req.getData(), urn),
                        Message.SUCCESS, "Templates"));
    }

    @PatchMapping(ApiConstants.Template.UPDATE)
    public ResponseEntity<GlobalApiRes<?>> updateTemplate(@Valid @RequestBody GlobalApiReq<NotificationTemplateReq> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        templateService.updateTemplate(req.getData().getId(), req.getData(), urn),
                        Message.UPDATE, "Template"));
    }

    @PatchMapping(ApiConstants.Template.TOGGLE)
    public ResponseEntity<GlobalApiRes<?>> toggleTemplate(@Valid @RequestBody GlobalApiReq<IDRequest> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        templateService.toggleTemplate(req.getData().getId(), urn),
                        Message.UPDATE, "Template status"));
    }

    @DeleteMapping(ApiConstants.Template.DELETE)
    public ResponseEntity<GlobalApiRes<?>> deleteTemplate(@Valid @RequestBody GlobalApiReq<IDRequest> req, @RequestHeader(GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(
                templateService.deleteTemplate(req.getData().getId(), urn),
                Message.DELETED, "Template"));
    }
}
