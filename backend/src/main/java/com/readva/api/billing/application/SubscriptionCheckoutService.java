package com.readva.api.billing.application;

import com.readva.api.billing.domain.ReaderSubscription;
import com.readva.api.billing.domain.BillingCycle;
import com.readva.api.billing.infrastructure.ReaderSubscriptionRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@ConditionalOnProperty(prefix = "readva.billing", name = "enabled", havingValue = "true")
public class SubscriptionCheckoutService {
    private final ReaderSubscriptionRepository repository;
    private final SubscriptionPaymentProvider provider;

    public SubscriptionCheckoutService(
            ReaderSubscriptionRepository repository, SubscriptionPaymentProvider provider) {
        this.repository = repository;
        this.provider = provider;
    }

    /** Cria a assinatura no provedor (sem transação aberta durante a chamada HTTP). */
    public String start(UUID readerId, String payerEmail, BillingCycle billingCycle) {
        if (billingCycle == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione um ciclo de cobrança.");
        }
        Instant now = Instant.now();
        Optional<ReaderSubscription> current = repository.findById(readerId);
        if (current.map(s -> s.isActiveAt(now)).orElse(false)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O leitor já possui assinatura ativa.");
        }
        SubscriptionPaymentProvider.CheckoutSession session =
                provider.createCheckout(readerId, payerEmail, billingCycle);
        ReaderSubscription subscription = current.orElseGet(() -> ReaderSubscription.inactive(readerId, now));
        subscription.registerCheckout(provider.name(), session.providerSubscriptionId(), now);
        repository.save(subscription);
        return session.checkoutUrl();
    }
}
