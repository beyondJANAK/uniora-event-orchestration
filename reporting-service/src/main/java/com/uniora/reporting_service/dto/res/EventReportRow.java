package com.uniora.reporting_service.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EventReportRow {
    private Long eventId;
    private String title;
    private String status;
    private String categoryName;
    private String eventTypeName;
    private String organizerName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String city;
    private Long confirmedBookings;
    private BigDecimal grossRevenue;
    private BigDecimal platformFees;
    private BigDecimal organizerNet;
}
