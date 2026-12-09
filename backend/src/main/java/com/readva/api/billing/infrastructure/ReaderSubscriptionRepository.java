package com.readva.api.billing.infrastructure;

import com.readva.api.billing.domain.ReaderSubscription;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReaderSubscriptionRepository extends JpaRepository<ReaderSubscription, UUID> {
    Optional<ReaderSubscription> findByProviderAndProviderSubscriptionId(
            String provider, String providerSubscriptionId);
}
