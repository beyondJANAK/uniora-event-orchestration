package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

// Structured data only - the actual PDF is rendered client-side (frontend uses jsPDF).
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReceiptRes {
    private String bookingNumber;
    private String eventTitle;
    private LocalDate eventStartDate;
    private LocalTime eventStartTime;
    private String venueName;
    private String venueCity;
    private List<BookingItemRes> items;
    private BigDecimal totalAmount;
    private String currencyCode;
    private String paymentGateway;
    private String paymentRef;
    private LocalDateTime paidAt;
    private String contactName;
    private String contactEmail;
}
