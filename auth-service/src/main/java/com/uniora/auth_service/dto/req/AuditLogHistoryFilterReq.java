package com.uniora.auth_service.dto.req;

import com.uniora.shared_library.dto.req.SearchFilter;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuditLogHistoryFilterReq extends SearchFilter {
    @NotNull
    private String tableName;
    @NotNull
    private String referenceId;
}