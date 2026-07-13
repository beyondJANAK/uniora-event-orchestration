package com.uniora.ems.dto.req;

import com.uniora.shared_library.dto.req.SearchFilter;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminBookingFilterReq extends SearchFilter {
    private String status;
}
