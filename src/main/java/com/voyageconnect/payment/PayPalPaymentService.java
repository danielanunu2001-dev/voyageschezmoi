package com.voyageconnect.payment;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * PayPal adapter stub. To implement real PayPal integration, use the official SDK and
 * read PayPal's server-side checkout docs. This class is a placeholder and will throw an exception
 * if enabled until implemented.
 */
@Service
@ConditionalOnProperty(name = "payment.provider", havingValue = "paypal")
public class PayPalPaymentService implements PaymentService {
    @Override
    public String charge(String userId, BigDecimal amount) {
        throw new UnsupportedOperationException("PayPal integration not implemented. See docs to enable and configure.");
    }

    @Override
    public com.voyageconnect.payment.PaymentIntentResponse createPaymentIntent(Long amountCents, String currency, java.util.Map<String, String> metadata) {
        throw new UnsupportedOperationException("PayPal payment intent not implemented in stub");
    }
}
