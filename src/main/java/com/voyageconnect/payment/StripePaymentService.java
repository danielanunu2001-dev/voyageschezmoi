package com.voyageconnect.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Stripe payment adapter using PaymentIntents. To enable, set application property `payment.provider=stripe`
 * and set env STRIPE_SECRET with your Stripe secret key. This creates PaymentIntents and returns clientSecret.
 */
@Service
@ConditionalOnProperty(name = "payment.provider", havingValue = "stripe")
public class StripePaymentService implements PaymentService {

    public StripePaymentService() {
        String key = System.getenv("STRIPE_SECRET");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("STRIPE_SECRET must be set to use StripePaymentService");
        }
        Stripe.apiKey = key;
    }

    @Override
    public String charge(String userId, BigDecimal amount) {
        // legacy fallback (not used when using PaymentIntents flow)
        throw new UnsupportedOperationException("Use PaymentIntent flow (createPaymentIntent) for Stripe");
    }

    @Override
    public PaymentIntentResponse createPaymentIntent(Long amountCents, String currency, Map<String, String> metadata) {
        try {
            PaymentIntentCreateParams.Builder builder = PaymentIntentCreateParams.builder()
                    .setAmount(amountCents)
                    .setCurrency(currency)
                    .setAutomaticPaymentMethods(PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build());

            // add metadata if provided
            if (metadata != null) {
                for (Map.Entry<String, String> e : metadata.entrySet()) {
                    builder.putMetadata(e.getKey(), e.getValue());
                }
            }

            PaymentIntentCreateParams params = builder.build();

            PaymentIntent intent = PaymentIntent.create(params);
            Long reservationId = null;
            if (metadata != null && metadata.get("reservationId") != null) {
                try {
                    reservationId = Long.parseLong(metadata.get("reservationId"));
                } catch (NumberFormatException ignored) {}
            }
            return new PaymentIntentResponse(intent.getClientSecret(), intent.getId(), amountCents, reservationId);
        } catch (StripeException e) {
            throw new RuntimeException("Stripe create PaymentIntent failed", e);
        }
    }
}
