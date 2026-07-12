package com.uniora.auth_service.controller;

import com.uniora.auth_service.constants.ApiConstants;
import com.uniora.auth_service.dto.req.AuditLogFilterReq;
import com.uniora.auth_service.dto.req.AuditLogHistoryFilterReq;
import com.uniora.auth_service.service.AuditLogsService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalApiConstants;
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
@RequestMapping(ApiConstants.Admin.ADMIN_URL + ApiConstants.Audit.AUDIT_PATH)
@RequiredArgsConstructor
public class AuditLogsController extends BaseController {
    private final AuditLogsService auditLogsService;

    @PostMapping(GlobalApiConstants.Generic.PAGE)
    public ResponseEntity<GlobalApiRes<?>> fetchAuditLogs(@RequestBody @Valid GlobalApiReq<AuditLogFilterReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        auditLogsService.fetchAuditLogs(req.getData(), urn),
                        Message.SUCCESS, "Audit logs fetched"));
    }

    @PostMapping(ApiConstants.Audit.LOG_HISTORY)
    public ResponseEntity<GlobalApiRes<?>> fetchAuditLogsHistory(@RequestBody @Valid GlobalApiReq<AuditLogHistoryFilterReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        auditLogsService.fetchAuditLogHistory(req.getData(), urn),
                        Message.SUCCESS, "Audit log history fetched"));
    }
}
