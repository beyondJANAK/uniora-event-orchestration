package com.uniora.ems.dto.req;

import com.uniora.shared_library.dto.req.SearchFilter;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminEventFilterReq extends SearchFilter {
    private String status;
}
