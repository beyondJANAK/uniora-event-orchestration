package com.uniora.ems.service.payment;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GatewayVerifyResult {
    private boolean success;
    private String gatewayRef;
    private String rawResponse;
    private String failureReason;
}
