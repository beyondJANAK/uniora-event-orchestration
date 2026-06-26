package com.uniora.ems.service.payment;

import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Payment;
import com.uniora.ems.enums.PaymentGateway;

import java.util.Map;

public interface PaymentGatewayService {
    PaymentGateway getGateway();

    GatewayInitiateResult initiate(Payment payment, Booking booking, String successUrl, String failureUrl);

    GatewayVerifyResult verify(Payment payment, Map<String, String> callbackParams);
}
