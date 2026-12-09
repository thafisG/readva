package com.readva.api.billing.application;

import com.readva.api.billing.domain.PaymentWebhookEvent;
import com.readva.api.billing.infrastructure.PaymentWebhookEventRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

/**
 * Controle de idempotência. Propositalmente sem @Transactional: cada chamada ao repository
 * usa a sua transação, e a violação da unique constraint (entrega simultânea) é tratada aqui.
 */
@Component
@ConditionalOnProperty(prefix = "readva.billing", name = "enabled", havingValue = "true")
public class PaymentWebhookEventStore {
    private final PaymentWebhookEventRepository repository;

    public PaymentWebhookEventStore(PaymentWebhookEventRepository repository) {
        this.repository = repository;
    }

    /** Vazio = já processado (ou em processamento por outra entrega): não processar de novo. */
    public Optional<PaymentWebhookEvent> begin(
            String provider, String eventKey, String topic, String resourceId) {
        Optional<PaymentWebhookEvent> existing = repository.findByProviderAndEventKey(provider, eventKey);
        if (existing.isPresent()) {
            PaymentWebhookEvent event = existing.get();
            if (event.isProcessed()) {
                return Optional.empty();
            }
            event.markAttempt();
            return Optional.of(repository.save(event));
        }
        try {
            return Optional.of(repository.saveAndFlush(
                    PaymentWebhookEvent.received(provider, eventKey, topic, resourceId, Instant.now())));
        } catch (DataIntegrityViolationException duplicate) {
            return Optional.empty();
        }
    }

    public void markProcessed(UUID id) {
        repository.findById(id).ifPresent(event -> {
            event.markProcessed(Instant.now());
            repository.save(event);
        });
    }

    public void markFailed(UUID id) {
        repository.findById(id).ifPresent(event -> {
            event.markFailed();
            repository.save(event);
        });
    }
}
