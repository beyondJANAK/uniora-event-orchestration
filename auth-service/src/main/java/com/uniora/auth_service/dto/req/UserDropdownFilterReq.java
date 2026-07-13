package com.uniora.auth_service.dto.req;

import com.uniora.shared_library.dto.req.SearchFilter;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDropdownFilterReq extends SearchFilter {
    private String userType;
}
