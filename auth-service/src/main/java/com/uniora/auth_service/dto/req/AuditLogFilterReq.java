package com.uniora.auth_service.dto.req;

import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.utils.annotation.ValidEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuditLogFilterReq extends SearchFilter {
    @ValidEnum(enumClass = AuditAction.class, nullable = true)
    private String action;

    private enum AuditAction {
        INSERT, UPDATE, DELETE, TRUNCATE
    }
}
