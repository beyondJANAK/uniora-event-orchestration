package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayoutAccountReq {
    @NotNull
    private String payoutMethod; // BANK | ESEWA | KHALTI
    private String bankName;
    private String accountHolderName;
    private String accountNumber;
    private String walletId;
}
