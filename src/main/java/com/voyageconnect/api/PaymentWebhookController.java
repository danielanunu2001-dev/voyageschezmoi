package com.voyageconnect.api;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.voyageconnect.booking.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentWebhookController {

    private static final Logger log = LoggerFactory.getLogger(PaymentWebhookController.class);
    private final BookingService bookingService;
    private final String webhookSecret;
    private final StripeWebhookVerifier webhookVerifier;

    public PaymentWebhookController(BookingService bookingService, StripeWebhookVerifier webhookVerifier, @Value("${stripe.webhook.secret:}") String webhookSecret) {
        this.bookingService = bookingService;
        this.webhookVerifier = webhookVerifier;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(@RequestBody String payload, @RequestHeader(value = "Stripe-Signature", required = false) String sigHeader) {
        Event event = null;

        if (webhookSecret != null && !webhookSecret.isBlank()) {
            if (sigHeader == null) {
                return ResponseEntity.badRequest().body("Missing Stripe-Signature header");
            }
            try {
                event = webhookVerifier.verify(payload, sigHeader, webhookSecret);
            } catch (SignatureVerificationException e) {
                log.warn("Invalid Stripe webhook signature", e);
                return ResponseEntity.status(400).body("Invalid signature");
            } catch (Exception e) {
                log.error("Failed to parse webhook", e);
                return ResponseEntity.badRequest().body("Invalid payload");
            }
        } else {
            // Fallback: try to parse event type simply (mock provider)
            try {
                com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
                Map m = om.readValue(payload, Map.class);
                String type = (String) m.get("type");
                Map data = (Map) m.get("data");
                Map obj = data != null ? (Map) data.get("object") : null;
                String id = obj != null && obj.get("id") != null ? (String) obj.get("id") : null;

                if ("payment_intent.succeeded".equals(type) && id != null) {
                    bookingService.processStripeWebhookEvent(null, type, id);
                    return ResponseEntity.ok("received");
                } else if ("payment_intent.payment_failed".equals(type) && id != null) {
                    bookingService.processStripeWebhookEvent(null, type, id);
                    return ResponseEntity.ok("received");
                } else {
                    return ResponseEntity.badRequest().body("unsupported event");
                }
            } catch (Exception e) {
                log.error("Failed to parse fallback webhook payload", e);
                return ResponseEntity.badRequest().build();
            }
        }

        String type = event.getType();
        log.info("Received webhook: {}", type);

        if ("payment_intent.succeeded".equals(type)) {
            PaymentIntent pi = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
            String piId = null;
            if (pi != null) {
                piId = pi.getId();
            } else {
                // try to extract id from raw object
                try {
                    Object raw = event.getData().getObject();
                    if (raw instanceof java.util.Map) {
                        Object idObj = ((java.util.Map) raw).get("id");
                        if (idObj != null) piId = idObj.toString();
                    }
                } catch (Exception e) {
                    log.debug("Could not extract payment_intent id from event data", e);
                }
            }
            if (piId != null) {
                bookingService.processStripeWebhookEvent(event.getId(), type, piId);
            }
        } else if ("payment_intent.payment_failed".equals(type)) {
            PaymentIntent pi = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
            String piId = null;
            if (pi != null) {
                piId = pi.getId();
            } else {
                try {
                    Object raw = event.getData().getObject();
                    if (raw instanceof java.util.Map) {
                        Object idObj = ((java.util.Map) raw).get("id");
                        if (idObj != null) piId = idObj.toString();
                    }
                } catch (Exception e) {
                    log.debug("Could not extract payment_intent id from event data", e);
                }
            }
            if (piId != null) {
                bookingService.processStripeWebhookEvent(event.getId(), type, piId);
            }
        }

        return ResponseEntity.ok("received");
    }
}
