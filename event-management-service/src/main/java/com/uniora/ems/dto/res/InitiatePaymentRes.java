package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// eSewa: formUrl + formFields (frontend builds and submits a real <form> POST).
// Khalti: paymentUrl only (frontend does a plain redirect).
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InitiatePaymentRes {
    private Long bookingId;
    private Long paymentId;
    private String gateway;
    private String formUrl;
    private Map<String, String> formFields;
    private String paymentUrl;
}
