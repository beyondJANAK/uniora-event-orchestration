package com.uniora.reporting_service.dto.res;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PayoutReportRow {
    private Long id;
    private Long organizerId;
    private String organizerName;
    private BigDecimal amount;
    private int bookingCount;
    private String note;
    private LocalDateTime paidAt;
}
