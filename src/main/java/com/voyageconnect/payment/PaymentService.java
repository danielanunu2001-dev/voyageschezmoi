package com.voyageconnect.payment;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentService {
    /**
     * Process a payment for the given amount. Implementations should integrate with real providers.
     * Returns a provider-specific transaction id.
     */
    String charge(String userId, BigDecimal amount);

    /**
     * Create a PaymentIntent (or provider equivalent) for the given amount (in cents) with metadata.
     * Returns clientSecret + id.
     */
    PaymentIntentResponse createPaymentIntent(Long amountCents, String currency, Map<String, String> metadata);
}