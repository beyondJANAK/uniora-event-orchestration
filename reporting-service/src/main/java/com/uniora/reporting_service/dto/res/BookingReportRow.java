package com.uniora.reporting_service.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingReportRow {
    private Long bookingId;
    private String bookingNumber;
    private String eventTitle;
    private String customerName;
    private String customerEmail;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal platformFeeAmount;
    private BigDecimal organizerNetAmount;
    private LocalDateTime createdDate;
}
