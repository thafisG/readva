package com.readva.api.billing.application;

import com.readva.api.billing.domain.ProviderSubscriptionState;
import java.util.Optional;
import java.util.UUID;

/** Porta para o provedor de cobrança (hoje: Mercado Pago). */
public interface SubscriptionPaymentProvider {
    String name();

    CheckoutSession createCheckout(UUID readerId, String payerEmail);

    Optional<ProviderSubscriptionState> fetchSubscription(String providerSubscriptionId);

    Optional<String> resolveSubscriptionIdFromPayment(String authorizedPaymentId);

    boolean isValidWebhookSignature(String signatureHeader, String requestId, String dataId);

    record CheckoutSession(String providerSubscriptionId, String checkoutUrl) {}
}
