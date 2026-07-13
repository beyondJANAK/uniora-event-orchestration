package com.uniora.auth_service.dto.res;

import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class AuditLogRes {
    private String id;
    private String tableName;
    private String referenceId;
    private String relId;
    private String action;
    private String actionBy;
    private OffsetDateTime actionDate;
    private Long txid;
    private String applicationName;
    private String ipAddress;
    @JsonRawValue
    private String rowData;
    @JsonRawValue
    private String changedFields;
    @JsonRawValue
    private String newData;
}

