package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Shared row shape for: customer "my bookings", organizer per-event attendee list,
// and admin cross-platform booking oversight.
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingListRes {
    private Long id;
    private String bookingNumber;
    private Long eventId;
    private String eventTitle;
    private String contactName;
    private String contactEmail;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdDate;
    private LocalDateTime cancelledAt;
    private String cancelledReason;
    private LocalDateTime refundedAt;
    private String refundNote;
    private boolean paymentConfirmed;
    private Long payoutId;
    private String refundAccountType;
    private String refundBankName;
    private String refundAccountHolderName;
    private String refundAccountNumber;
    private String refundWalletId;
}
