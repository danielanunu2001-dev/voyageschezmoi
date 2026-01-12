package com.voyageconnect.api;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;

public interface StripeWebhookVerifier {
    Event verify(String payload, String sigHeader, String secret) throws SignatureVerificationException;
}
