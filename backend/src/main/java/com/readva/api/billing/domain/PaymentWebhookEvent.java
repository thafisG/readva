package com.readva.api.billing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_webhook_event")
public class PaymentWebhookEvent {
    @Id
    private UUID id;

    @Column(nullable = false, length = 40)
    private String provider;

    @Column(name = "event_key", nullable = false, length = 200)
    private String eventKey;

    @Column(nullable = false, length = 60)
    private String topic;

    @Column(name = "resource_id", length = 160)
    private String resourceId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    protected PaymentWebhookEvent() {}

    public static PaymentWebhookEvent received(
            String provider, String eventKey, String topic, String resourceId, Instant now) {
        PaymentWebhookEvent event = new PaymentWebhookEvent();
        event.id = UUID.randomUUID();
        event.provider = provider;
        event.eventKey = eventKey;
        event.topic = topic;
        event.resourceId = resourceId;
        event.status = "RECEIVED";
        event.attempts = 1;
        event.receivedAt = now;
        return event;
    }

    public void markAttempt() { this.attempts++; this.status = "RECEIVED"; }
    public void markProcessed(Instant now) { this.status = "PROCESSED"; this.processedAt = now; }
    public void markFailed() { this.status = "FAILED"; }
    public boolean isProcessed() { return "PROCESSED".equals(status); }
    public UUID getId() { return id; }
}
