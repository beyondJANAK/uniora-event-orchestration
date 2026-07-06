package com.uniora.ems.service.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uniora.ems.entity.Booking;
import com.uniora.ems.entity.Payment;
import com.uniora.ems.enums.PaymentGateway;
import com.uniora.shared_library.utils.web_client.MonoWebClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.cloud.context.config.annotation.RefreshScope;

// eSewa ePay v2 sandbox integration. The customer's browser must literally POST the form
// eSewa gives back (it rejects fetch/XHR submissions), so initiate() only builds the field
// map - the frontend renders+submits the real <form>. verify() never trusts the redirect
// alone: it re-checks the signature AND independently calls the status-check API before
// treating a payment as successful.
@Slf4j
@Service
@RefreshScope
@RequiredArgsConstructor
public class EsewaPaymentService implements PaymentGatewayService {

    private final MonoWebClient monoWebClient;
    private final ObjectMapper objectMapper;

    @Value("${services.esewa.form-url}")
    private String formUrl;

    @Value("${services.esewa.status-url}")
    private String statusUrl;

    @Value("${services.esewa.product-code}")
    private String productCode;

    @Value("${services.esewa.secret-key}")
    private String secretKey;

    @Override
    public PaymentGateway getGateway() {
        return PaymentGateway.ESEWA;
    }

    @Override
    public GatewayInitiateResult initiate(Payment payment, Booking booking, String successUrl, String failureUrl) {
        String totalAmount = payment.getAmount().stripTrailingZeros().toPlainString();
        String signedFieldNames = "total_amount,transaction_uuid,product_code";
        String message = "total_amount=" + totalAmount + ",transaction_uuid=" + payment.getMerchantTxnId() + ",product_code=" + productCode;
        String signature = sign(message);

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("amount", totalAmount);
        fields.put("tax_amount", "0");
        fields.put("total_amount", totalAmount);
        fields.put("transaction_uuid", payment.getMerchantTxnId());
        fields.put("product_code", productCode);
        fields.put("product_service_charge", "0");
        fields.put("product_delivery_charge", "0");
        fields.put("success_url", successUrl);
        fields.put("failure_url", failureUrl);
        fields.put("signed_field_names", signedFieldNames);
        fields.put("signature", signature);

        return GatewayInitiateResult.builder()
                .formUrl(formUrl)
                .formFields(fields)
                .build();
    }

    @Override
    public GatewayVerifyResult verify(Payment payment, Map<String, String> callbackParams) {
        String encodedData = callbackParams.get("data");
        if (encodedData == null) {
            return GatewayVerifyResult.builder().success(false).failureReason("Missing eSewa response data").build();
        }

        try {
            String decoded = new String(Base64.getDecoder().decode(encodedData), StandardCharsets.UTF_8);
            Map<String, Object> data = objectMapper.readValue(decoded, Map.class);

            String signedFieldNames = String.valueOf(data.get("signed_field_names"));
            String[] fieldNames = signedFieldNames.split(",");
            StringBuilder message = new StringBuilder();
            for (int i = 0; i < fieldNames.length; i++) {
                if (i > 0) {
                    message.append(",");
                }
                message.append(fieldNames[i]).append("=").append(data.get(fieldNames[i]));
            }
            String expectedSignature = sign(message.toString());
            if (!expectedSignature.equals(data.get("signature"))) {
                return GatewayVerifyResult.builder().success(false).rawResponse(decoded).failureReason("Signature mismatch on eSewa redirect").build();
            }

            String transactionUuid = String.valueOf(data.get("transaction_uuid"));
            String totalAmount = String.valueOf(data.get("total_amount"));
            String statusCheckUrl = statusUrl + "?product_code=" + productCode + "&total_amount=" + totalAmount + "&transaction_uuid=" + transactionUuid;
            Map<String, Object> statusRes = monoWebClient.doGet(new ParameterizedTypeReference<Map<String, Object>>() {}, statusCheckUrl).block();

            String status = statusRes != null ? String.valueOf(statusRes.get("status")) : null;
            boolean success = "COMPLETE".equals(status);
            return GatewayVerifyResult.builder()
                    .success(success)
                    .gatewayRef(String.valueOf(data.get("transaction_code")))
                    .rawResponse(decoded + " | status-check: " + statusRes)
                    .failureReason(success ? null : "eSewa status-check returned: " + status)
                    .build();
        } catch (Exception e) {
            log.error("eSewa verification failed for merchantTxnId={}: {}", payment.getMerchantTxnId(), e.getMessage());
            return GatewayVerifyResult.builder().success(false).failureReason("eSewa verification error: " + e.getMessage()).build();
        }
    }

    private String sign(String message) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute eSewa signature", e);
        }
    }
}
