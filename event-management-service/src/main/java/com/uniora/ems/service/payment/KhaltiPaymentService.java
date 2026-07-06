package com.uniora.ems.service.payment;

import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Payment;
import com.uniora.ems.enums.PaymentGateway;
import com.uniora.shared_library.utils.web_client.MonoWebClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;

import java.math.BigDecimal;
import java.util.Map;

// Khalti ePayment v2 sandbox integration - plain initiate (returns a hosted payment_url to
// redirect the browser to) + lookup (server-to-server verification by pidx). Khalti amounts
// are in paisa (rupees * 100).
@Slf4j
@Service
@RefreshScope
@RequiredArgsConstructor
public class KhaltiPaymentService implements PaymentGatewayService {

    private final MonoWebClient monoWebClient;

    @Value("${services.khalti.base-url}")
    private String baseUrl;

    @Value("${services.khalti.secret-key}")
    private String secretKey;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    public PaymentGateway getGateway() {
        return PaymentGateway.KHALTI;
    }

    @Override
    public GatewayInitiateResult initiate(Payment payment, Booking booking, String successUrl, String failureUrl) {
        Map<String, Object> body = Map.of(
                "return_url", successUrl,
                "website_url", frontendUrl,
                "amount", payment.getAmount().multiply(BigDecimal.valueOf(100)).intValue(),
                "purchase_order_id", payment.getMerchantTxnId(),
                "purchase_order_name", "Booking " + payment.getMerchantTxnId(),
                "customer_info", Map.of("name", booking.getContactName(), "email", booking.getContactEmail())
        );

        LinkedMultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add("Authorization", "Key " + secretKey);

        Map<String, Object> res = monoWebClient
                .doPostWithPostBodyHeadersAndTypeReference(new ParameterizedTypeReference<Map<String, Object>>() {}, body, baseUrl + "/epayment/initiate/", headers)
                .block();

        if (res == null || res.get("pidx") == null) {
            throw new IllegalStateException("Khalti initiate returned no pidx");
        }

        return GatewayInitiateResult.builder()
                .gatewayRef(String.valueOf(res.get("pidx")))
                .paymentUrl(String.valueOf(res.get("payment_url")))
                .build();
    }

    @Override
    public GatewayVerifyResult verify(Payment payment, Map<String, String> callbackParams) {
        try {
            LinkedMultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
            headers.add("Authorization", "Key " + secretKey);

            Map<String, Object> body = Map.of("pidx", payment.getGatewayRef());
            Map<String, Object> res = monoWebClient
                    .doPostWithPostBodyHeadersAndTypeReference(new ParameterizedTypeReference<Map<String, Object>>() {}, body, baseUrl + "/epayment/lookup/", headers)
                    .block();

            String status = res != null ? String.valueOf(res.get("status")) : null;
            boolean success = "Completed".equals(status);
            return GatewayVerifyResult.builder()
                    .success(success)
                    .gatewayRef(res != null ? String.valueOf(res.get("transaction_id")) : null)
                    .rawResponse(String.valueOf(res))
                    .failureReason(success ? null : "Khalti lookup returned status: " + status)
                    .build();
        } catch (Exception e) {
            log.error("Khalti verification failed for merchantTxnId={}: {}", payment.getMerchantTxnId(), e.getMessage());
            return GatewayVerifyResult.builder().success(false).failureReason("Khalti verification error: " + e.getMessage()).build();
        }
    }
}
