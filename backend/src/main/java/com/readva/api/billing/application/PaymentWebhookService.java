package com.readva.api.billing.application;

import com.readva.api.billing.domain.PaymentWebhookEvent;
import com.readva.api.billing.domain.ProviderSubscriptionState;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@ConditionalOnProperty(prefix = "readva.billing", name = "enabled", havingValue = "true")
public class PaymentWebhookService {
    private static final Logger log = LoggerFactory.getLogger(PaymentWebhookService.class);
    private static final String PREAPPROVAL = "subscription_preapproval";
    private static final String AUTHORIZED_PAYMENT = "subscription_authorized_payment";
    private static final Set<String> SUPPORTED = Set.of(PREAPPROVAL, AUTHORIZED_PAYMENT);

    private final SubscriptionPaymentProvider provider;
    private final PaymentWebhookEventStore eventStore;
    private final SubscriptionStateUpdater updater;

    public PaymentWebhookService(
            SubscriptionPaymentProvider provider,
            PaymentWebhookEventStore eventStore,
            SubscriptionStateUpdater updater) {
        this.provider = provider;
        this.eventStore = eventStore;
        this.updater = updater;
    }

    public record Notification(
            String topic, String notificationId, String dataId, String requestId, String signature) {}

    /**
     * 1) valida a assinatura; 2) registra o evento (idempotência); 3) consulta o estado real no
     * provedor; 4) aplica. O corpo da notificação nunca decide o acesso. Se algo falhar, a exceção
     * sobe (HTTP 5xx) e o provedor reenvia.
     */
    public void handle(Notification n) {
        if (!provider.isValidWebhookSignature(n.signature(), n.requestId(), n.dataId())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (n.topic() == null || n.dataId() == null || !SUPPORTED.contains(n.topic())) {
            return;
        }
        String uniquePart = n.notificationId() != null ? n.notificationId() : n.requestId();
        if (uniquePart == null) {
            return;
        }
        Optional<PaymentWebhookEvent> event = eventStore.begin(
                provider.name(), n.topic() + ":" + uniquePart, n.topic(), n.dataId());
        if (event.isEmpty()) {
            return;
        }
        try {
            process(n);
            eventStore.markProcessed(event.get().getId());
        } catch (RuntimeException exception) {
            eventStore.markFailed(event.get().getId());
            log.warn("Falha ao processar webhook topic={} resourceId={} erro={}",
                    n.topic(), n.dataId(), exception.getClass().getSimpleName());
            throw exception;
        }
    }

    private void process(Notification n) {
        if (AUTHORIZED_PAYMENT.equals(n.topic())) {
            provider.fetchAuthorizedPayment(n.dataId())
                    .filter(SubscriptionPaymentProvider.AuthorizedPayment::isApproved)
                    .ifPresent(payment -> applySubscription(payment.subscriptionId(), payment.externalReference()));
            return;
        }

        // O Mercado Pago notifica a autorização antes de confirmar a primeira cobrança.
        // Acesso só é concedido por uma fatura efetivamente aprovada; aqui tratamos cancelamento/pausa.
        provider.fetchSubscription(n.dataId())
                .filter(state -> state.status() == ProviderSubscriptionState.Status.CANCELLED
                        || state.status() == ProviderSubscriptionState.Status.PAUSED)
                .ifPresent(state -> {
                    boolean changed = updater.apply(provider.name(), state);
                    log.info("Webhook aplicado subscriptionId={} status={} alterou={}",
                            state.providerSubscriptionId(), state.status(), changed);
                });
    }

    private void applySubscription(String subscriptionId, String paymentReference) {
        if (subscriptionId == null) {
            return;
        }
        provider.fetchSubscription(subscriptionId).ifPresent(state -> {
            if (paymentReference == null || !paymentReference.equalsIgnoreCase(state.externalReference())) {
                return;
            }
            boolean changed = updater.apply(provider.name(), state);
            log.info("Webhook aplicado subscriptionId={} status={} alterou={}",
                    subscriptionId, state.status(), changed);
        });
    }
}
