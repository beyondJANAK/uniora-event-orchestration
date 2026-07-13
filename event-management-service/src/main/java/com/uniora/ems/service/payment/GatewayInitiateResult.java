package com.uniora.ems.service.payment;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

// eSewa populates formUrl+formFields (browser must POST a real <form>); Khalti populates
// paymentUrl (plain redirect) and gatewayRef (their pidx, stored on the Payment row).
@Getter
@Builder
public class GatewayInitiateResult {
    private String gatewayRef;
    private String formUrl;
    private Map<String, String> formFields;
    private String paymentUrl;
}
