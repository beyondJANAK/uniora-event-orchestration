package com.uniora.auth_service.dto.req;

import com.uniora.auth_service.enums.user.VerificationStatus;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.utils.annotation.ValidEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrganizersFilterReq extends SearchFilter {
    @ValidEnum(enumClass = VerificationStatus.class, nullable = true)
    private String verificationStatus;
}
