package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Map;
import java.util.UUID;

// eSewa/Khalti redirect the customer's browser straight here after payment - no Uniora auth
// token, no URN/deviceId headers (whitelisted in GlobalAppConstants accordingly). This controller
// never returns JSON; it always finishes by 302-redirecting the browser to a frontend result page.
@Slf4j
@RefreshScope
@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Booking.BOOKINGS_URL)
public class PaymentCallbackController {
    private final BookingService bookingService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @GetMapping(ApiConstants.Booking.PAYMENT_CALLBACK)
    public ResponseEntity<Void> handleCallback(@PathVariable String gateway, @PathVariable String txn, @PathVariable String outcome, @RequestParam Map<String, String> params) {
        String urn = "gateway-callback-" + UUID.randomUUID();
        Long bookingId = null;
        try {
            bookingId = bookingService.handleGatewayCallback(gateway, txn, outcome, params, urn).bookingId();
        } catch (Exception e) {
            log.error("Payment callback failed for gateway={}, txn={}: {}", gateway, txn, e.getMessage());
        }

        String redirectUrl = bookingId != null
                ? frontendUrl + "/bookings/" + bookingId + "/result"
                : frontendUrl + "/bookings/result?status=error";

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, URI.create(redirectUrl).toString())
                .build();
    }
}
