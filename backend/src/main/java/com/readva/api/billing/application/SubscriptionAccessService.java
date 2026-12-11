package com.readva.api.billing.application;

import com.readva.api.billing.domain.ReaderSubscription;
import com.readva.api.billing.domain.BillingCycle;
import com.readva.api.billing.infrastructure.ReaderSubscriptionRepository;
import com.readva.api.billing.infrastructure.BillingProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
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
                .orElseGet(() -> SubscriptionAccess.free(properties));
    }

    private SubscriptionAccess toAccess(ReaderSubscription subscription) {
        // PLUS enquanto ativa, ou cancelada mas dentro do período já pago.
        return subscription.grantsAccessAt(Instant.now())
                ? SubscriptionAccess.plus(subscription.getCurrentPeriodEndsAt(), properties)
                : SubscriptionAccess.free(properties);
    }

    public record SubscriptionAccess(
            String plan,
            boolean premium,
            Instant validUntil,
            boolean checkoutAvailable,
            BigDecimal monthlyAmount,
            String currency,
            List<BillingCycleOffer> billingCycles) {
        static SubscriptionAccess free(BillingProperties properties) {
            return new SubscriptionAccess(
                    "FREE", false, null, properties.enabled(),
                    properties.mercadoPago().amount(), properties.mercadoPago().currency(),
                    offers(properties.mercadoPago().amount()));
        }

        static SubscriptionAccess plus(Instant validUntil, BillingProperties properties) {
            return new SubscriptionAccess(
                    "PLUS", true, validUntil, properties.enabled(),
                    properties.mercadoPago().amount(), properties.mercadoPago().currency(),
                    offers(properties.mercadoPago().amount()));
        }

        private static List<BillingCycleOffer> offers(BigDecimal monthlyAmount) {
            return Arrays.stream(BillingCycle.values())
                    .map(cycle -> new BillingCycleOffer(
                            cycle, cycle.months(), cycle.label(), cycle.amountFor(monthlyAmount)))
                    .toList();
        }
    }

    public record BillingCycleOffer(BillingCycle code, int months, String label, BigDecimal totalAmount) {}
}
