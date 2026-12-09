package com.readva.api.billing.application;

import com.readva.api.billing.domain.ReaderSubscription;
import com.readva.api.billing.infrastructure.ReaderSubscriptionRepository;
import com.readva.api.billing.infrastructure.BillingProperties;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionAccessService {
    private final ReaderSubscriptionRepository repository;
    private final BillingProperties properties;

    public SubscriptionAccessService(ReaderSubscriptionRepository repository, BillingProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public SubscriptionAccess getAccess(UUID readerId) {
        return repository.findById(readerId)
                .map(this::toAccess)
                .orElseGet(() -> SubscriptionAccess.free(properties.enabled()));
    }

    private SubscriptionAccess toAccess(ReaderSubscription subscription) {
        // PLUS enquanto ativa, ou cancelada mas dentro do período já pago.
        return subscription.grantsAccessAt(Instant.now())
                ? SubscriptionAccess.plus(subscription.getCurrentPeriodEndsAt(), properties.enabled())
                : SubscriptionAccess.free(properties.enabled());
    }

    public record SubscriptionAccess(String plan, boolean premium, Instant validUntil, boolean checkoutAvailable) {
        static SubscriptionAccess free(boolean checkoutAvailable) {
            return new SubscriptionAccess("FREE", false, null, checkoutAvailable);
        }

        static SubscriptionAccess plus(Instant validUntil, boolean checkoutAvailable) {
            return new SubscriptionAccess("PLUS", true, validUntil, checkoutAvailable);
        }
    }
}
