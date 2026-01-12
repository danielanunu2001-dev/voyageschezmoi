package com.voyageconnect.payment;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mock payment service returning fake transaction ids. Replace with Stripe/PayPal adapters.
 */
@Service
public class MockPaymentService implements PaymentService {
    @Override
    public String charge(String userId, BigDecimal amount) {
        // simulate success
        return "MOCK-" + UUID.randomUUID();
    }

    @Override
    public PaymentIntentResponse createPaymentIntent(Long amountCents, String currency, Map<String, String> metadata) {
        // Return a fake client secret and id. If metadata contains reservationId, include it in response.
        String id = "pi_" + UUID.randomUUID();
        String clientSecret = "cs_" + UUID.randomUUID();
        Long reservationId = null;
        if (metadata != null && metadata.get("reservationId") != null) {
            try {
                reservationId = Long.parseLong(metadata.get("reservationId"));
            } catch (NumberFormatException ignored) {}
        }
        return new PaymentIntentResponse(clientSecret, id, amountCents, reservationId);
    }
}