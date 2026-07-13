package com.uniora.reporting_service.dto.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportFilterReq {
    private String searchValue = "";
    private String status;
}
