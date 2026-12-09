package com.readva.api.billing.domain;

import java.time.Instant;
import java.util.Locale;

/** Estado de uma assinatura como informado pelo provedor de pagamento. */
public record ProviderSubscriptionState(
        String providerSubscriptionId,
        String externalReference,
        Status status,
        Instant nextPaymentDate) {

    public enum Status {
        PENDING, AUTHORIZED, PAUSED, CANCELLED, UNKNOWN;

        public static Status fromProvider(String raw) {
            if (raw == null) {
                return UNKNOWN;
            }
            return switch (raw.toLowerCase(Locale.ROOT)) {
                case "pending" -> PENDING;
                case "authorized" -> AUTHORIZED;
                case "paused" -> PAUSED;
                case "cancelled", "canceled" -> CANCELLED;
                default -> UNKNOWN;
            };
        }
    }
}
