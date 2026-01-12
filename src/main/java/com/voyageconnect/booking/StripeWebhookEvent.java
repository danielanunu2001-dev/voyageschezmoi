package com.voyageconnect.booking;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "stripe_webhook_event")
public class StripeWebhookEvent {

    @Id
    private String id; // Stripe event id

    private OffsetDateTime processedAt;

    public StripeWebhookEvent() {}

    public StripeWebhookEvent(String id) {
        this.id = id;
        this.processedAt = OffsetDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public OffsetDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(OffsetDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
