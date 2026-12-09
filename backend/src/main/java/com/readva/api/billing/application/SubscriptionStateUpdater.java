package com.readva.api.billing.application;

import com.readva.api.billing.domain.ProviderSubscriptionState;
import com.readva.api.billing.infrastructure.ReaderSubscriptionRepository;
import java.time.Instant;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(prefix = "readva.billing", name = "enabled", havingValue = "true")
public class SubscriptionStateUpdater {
    private final ReaderSubscriptionRepository repository;

    public SubscriptionStateUpdater(ReaderSubscriptionRepository repository) {
        this.repository = repository;
    }

    /**
     * Só atualiza assinaturas que o próprio Readva criou no checkout (id do provedor conhecido)
     * e cujo external_reference coincide com o leitor dono do registro.
     */
    @Transactional
    public boolean apply(String provider, ProviderSubscriptionState state) {
        return repository
                .findByProviderAndProviderSubscriptionId(provider, state.providerSubscriptionId())
                .filter(s -> s.getReaderId().toString().equalsIgnoreCase(state.externalReference()))
                .map(s -> s.applyProviderState(state, Instant.now()))
                .orElse(false);
    }
}
