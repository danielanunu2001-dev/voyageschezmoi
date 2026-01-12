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

        ResponseEntity<String> resp = restTemplate.postForEntity("http://localhost:" + port + "/api/payment/webhook", req, String.class);

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        verify(bookingService, times(1)).processStripeWebhookEvent(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq("payment_intent.succeeded"), org.mockito.ArgumentMatchers.eq("pi_123"));
    }
}
