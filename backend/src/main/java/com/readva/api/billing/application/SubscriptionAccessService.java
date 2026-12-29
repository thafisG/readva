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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionAccessService {
    private final ReaderSubscriptionRepository repository;
    private final BillingProperties properties;
    private final BigDecimal plusAnnualPrice;
    private final BigDecimal plusRegularAnnualPrice;

    public SubscriptionAccessService(
            ReaderSubscriptionRepository repository,
            BillingProperties properties,
            @Value("${readva.plus.annual-price:249.90}") BigDecimal plusAnnualPrice,
            @Value("${readva.plus.regular-annual-price:300.00}") BigDecimal plusRegularAnnualPrice) {
        this.repository = repository;
        this.properties = properties;
        this.plusAnnualPrice = plusAnnualPrice;
        this.plusRegularAnnualPrice = plusRegularAnnualPrice;
    }

    @Transactional(readOnly = true)
    public SubscriptionAccess getAccess(UUID readerId) {
        return repository.findById(readerId)
                .map(this::toAccess)
                .orElseGet(() -> SubscriptionAccess.free(properties, plusAnnualPrice, plusRegularAnnualPrice));
    }

    public boolean hasPlusAccess(UUID readerId) {
        return repository.findById(readerId)
                .map(subscription -> subscription.grantsAccessAt(Instant.now()))
                .orElse(false);
    }

    private SubscriptionAccess toAccess(ReaderSubscription subscription) {
        // PLUS enquanto ativa, ou cancelada mas dentro do período já pago.
        return subscription.grantsAccessAt(Instant.now())
                ? SubscriptionAccess.plus(subscription.getCurrentPeriodEndsAt(), properties, plusAnnualPrice, plusRegularAnnualPrice)
                : SubscriptionAccess.free(properties, plusAnnualPrice, plusRegularAnnualPrice);
    }

    public record SubscriptionAccess(
            String plan,
            boolean premium,
            Instant validUntil,
            boolean checkoutAvailable,
            BigDecimal monthlyAmount,
            String currency,
            List<BillingCycleOffer> billingCycles,
            BigDecimal annualPrice,
            BigDecimal regularAnnualPrice) {
        static SubscriptionAccess free(BillingProperties properties, BigDecimal annualPrice, BigDecimal regularAnnualPrice) {
            return new SubscriptionAccess(
                    "FREE", false, null, properties.enabled(),
                    properties.mercadoPago().amount(), properties.mercadoPago().currency(),
                    offers(properties.mercadoPago().amount()), annualPrice, regularAnnualPrice);
        }

        static SubscriptionAccess plus(Instant validUntil, BillingProperties properties, BigDecimal annualPrice, BigDecimal regularAnnualPrice) {
            return new SubscriptionAccess(
                    "PLUS", true, validUntil, properties.enabled(),
                    properties.mercadoPago().amount(), properties.mercadoPago().currency(),
                    offers(properties.mercadoPago().amount()), annualPrice, regularAnnualPrice);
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
