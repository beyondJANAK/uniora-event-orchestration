package com.uniora.ems.dto.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancelBookingReq {
    private String reason;
    // Refund account details — only meaningful when cancelling a CONFIRMED (paid) booking.
    private String refundAccountType; // BANK | ESEWA | KHALTI
    private String refundBankName;
    private String refundAccountHolderName;
    private String refundAccountNumber;
    private String refundWalletId;
}
