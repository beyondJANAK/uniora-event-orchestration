package com.uniora.auth_service.service;

import com.uniora.auth_service.dto.req.AuditLogFilterReq;
import com.uniora.auth_service.dto.req.AuditLogHistoryFilterReq;
import com.uniora.auth_service.dto.res.AuditLogRes;
import com.uniora.auth_service.mapper.AuditLogMapper;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogsService {
    private final AuditLogMapper auditLogMapper;
    private final String className = this.getClass().getName();

    public PaginatedRes<AuditLogRes> fetchAuditLogs(AuditLogFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(auditLogMapper.fetchAuditLogs(req.getPagination(), req.getSearchValue(), req.getAction(), req.getFromDate(), req.getToDate()));
    }

    public PaginatedRes<AuditLogRes> fetchAuditLogHistory(AuditLogHistoryFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(auditLogMapper.fetchAuditLogHistory(req.getPagination(), req.getTableName(), req.getReferenceId()));
    }
}