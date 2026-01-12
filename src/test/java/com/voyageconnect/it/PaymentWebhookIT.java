package com.voyageconnect.it;

import com.voyageconnect.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = "stripe.webhook.secret=test_secret")
class PaymentWebhookIT {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private com.voyageconnect.api.StripeWebhookVerifier webhookVerifier;

    @Autowired
    private com.voyageconnect.api.PaymentWebhookController controller;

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
    void webhook_with_valid_signature_is_processed() throws Exception {
        String payload = "{\"type\":\"payment_intent.succeeded\", \"data\": {\"object\": {\"id\": \"pi_123\"}}}";
        String sig = computeStripeSignature(payload, "test_secret");

        HttpHeaders headers = new HttpHeaders();
        headers.add("Stripe-Signature", sig);
        headers.add("Content-Type", "application/json");

        HttpEntity<String> req = new HttpEntity<>(payload, headers);

        // Prepare a mocked Stripe Event like in the unit tests so the controller processes it
        com.stripe.model.Event evt = org.mockito.Mockito.mock(com.stripe.model.Event.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
        com.stripe.model.PaymentIntent pi = org.mockito.Mockito.mock(com.stripe.model.PaymentIntent.class);
        org.mockito.Mockito.when(evt.getType()).thenReturn("payment_intent.succeeded");
        org.mockito.Mockito.when(evt.getId()).thenReturn("evt_1");
        org.mockito.Mockito.when(pi.getId()).thenReturn("pi_123");
        org.mockito.Mockito.when(evt.getDataObjectDeserializer().getObject()).thenReturn(java.util.Optional.of(pi));

        org.mockito.Mockito.when(webhookVerifier.verify(payload, sig, "test_secret")).thenReturn(evt);

        ResponseEntity<String> resp = restTemplate.postForEntity("http://localhost:" + port + "/api/payment/webhook", req, String.class);

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        // allow up to 5s for the controller to invoke the booking service (stable under load)
        verify(bookingService, org.mockito.Mockito.timeout(5000).times(1)).processStripeWebhookEvent(org.mockito.ArgumentMatchers.eq("evt_1"), org.mockito.ArgumentMatchers.eq("payment_intent.succeeded"), org.mockito.ArgumentMatchers.eq("pi_123"));
    }
}
