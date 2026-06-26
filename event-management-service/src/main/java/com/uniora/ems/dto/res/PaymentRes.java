package com.uniora.ems.dto.res;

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
public class PaymentRes {
    private Long id;
    private String gateway;
    private String status;
    private BigDecimal amount;
    private String gatewayRef;
    private LocalDateTime verifiedAt;
    private String failureReason;
}
