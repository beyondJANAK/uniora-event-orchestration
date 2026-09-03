package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingRes {
    private Long id;
    private String bookingNumber;
    private Long eventId;
    private String eventTitle;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal platformFeeAmount;
    private BigDecimal organizerNetAmount;
    private String currencyCode;
    private String contactName;
    private String contactEmail;
    private String contactPhone;
    private LocalDateTime expiresAt;
    private LocalDateTime createdDate;
    private LocalDateTime cancelledAt;
    private String cancelledReason;
    private LocalDateTime checkedInAt;
    private List<BookingItemRes> items;
    private PaymentRes latestPayment;
}
