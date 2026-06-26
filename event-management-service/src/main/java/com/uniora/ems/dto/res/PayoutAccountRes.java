package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayoutAccountRes {
    private Long organizerId;
    private String payoutMethod;
    private String bankName;
    private String accountHolderName;
    private String accountNumber;
    private String walletId;
}
