package com.voyageconnect.api;

import com.voyageconnect.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@WebMvcTest(PaymentWebhookController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = "stripe.webhook.secret=test_secret")
class PaymentWebhookControllerSignatureTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private StripeWebhookVerifier webhookVerifier;

    private String computeStripeSignature(String payload, String secret) throws Exception {
        long t = System.currentTimeMillis() / 1000L;
        String signedPayload = t + "." + payload;
        Mac hmac = Mac.getInstance("HmacSHA256");
        hmac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] sig = hmac.doFinal(signedPayload.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : sig) {
            sb.append(String.format("%02x", b));
        }
        return "t=" + t + ",v1=" + sb.toString();
    }

    @Test
    void webhook_with_valid_signature_calls_confirm() throws Exception {
        String payload = "{\"type\":\"payment_intent.succeeded\", \"data\": {\"object\": {\"id\": \"pi_123\"}}}";
        String sig = computeStripeSignature(payload, "test_secret");

        com.stripe.model.Event evt = org.mockito.Mockito.mock(com.stripe.model.Event.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
        com.stripe.model.PaymentIntent pi = org.mockito.Mockito.mock(com.stripe.model.PaymentIntent.class);
        org.mockito.Mockito.when(evt.getType()).thenReturn("payment_intent.succeeded");
        org.mockito.Mockito.when(evt.getId()).thenReturn("evt_1");
        org.mockito.Mockito.when(pi.getId()).thenReturn("pi_123");
        org.mockito.Mockito.when(evt.getDataObjectDeserializer().getObject()).thenReturn(java.util.Optional.of(pi));

        org.mockito.Mockito.when(webhookVerifier.verify(payload, sig, "test_secret")).thenReturn(evt);

        mockMvc.perform(post("/api/payment/webhook").header("Stripe-Signature", sig).contentType("application/json").characterEncoding("UTF-8").content(payload))
                .andExpect(status().isOk());

        verify(bookingService, times(1)).processStripeWebhookEvent(org.mockito.ArgumentMatchers.eq("evt_1"), org.mockito.ArgumentMatchers.eq("payment_intent.succeeded"), org.mockito.ArgumentMatchers.eq("pi_123"));
    }

    @Test
    void webhook_with_invalid_signature_returns_400() throws Exception {
        String payload = "{\"type\":\"payment_intent.succeeded\", \"data\": {\"object\": {\"id\": \"pi_123\"}}}";
        String sig = "t=123,v1=deadbeef";

        org.mockito.Mockito.when(webhookVerifier.verify(payload, sig, "test_secret")).thenThrow(new com.stripe.exception.SignatureVerificationException("No signatures found", null));

        mockMvc.perform(post("/api/payment/webhook").header("Stripe-Signature", sig).contentType("application/json").characterEncoding("UTF-8").content(payload))
                .andExpect(status().isBadRequest());

        verify(bookingService, times(0)).processStripeWebhookEvent(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void stripe_sdk_constructEvent_accepts_computed_signature() throws Exception {
        String payload = "{\"type\":\"payment_intent.succeeded\", \"data\": {\"object\": {\"id\": \"pi_123\"}}}";
        String sig = computeStripeSignature(payload, "test_secret");

        com.stripe.model.Event event = com.stripe.net.Webhook.constructEvent(payload, sig, "test_secret");
        org.junit.jupiter.api.Assertions.assertEquals("payment_intent.succeeded", event.getType());
    }
}
