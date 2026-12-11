package com.readva.api.billing.application;

import com.readva.api.billing.domain.ProviderSubscriptionState;
import com.readva.api.billing.domain.BillingCycle;
import java.util.Optional;
import java.util.UUID;

/** Porta para o provedor de cobrança (hoje: Mercado Pago). */
public interface SubscriptionPaymentProvider {
    String name();

    CheckoutSession createCheckout(UUID readerId, String payerEmail, BillingCycle billingCycle);

    Optional<ProviderSubscriptionState> fetchSubscription(String providerSubscriptionId);

    Optional<AuthorizedPayment> fetchAuthorizedPayment(String authorizedPaymentId);

    boolean isValidWebhookSignature(String signatureHeader, String requestId, String dataId);

    record CheckoutSession(String providerSubscriptionId, String checkoutUrl) {}

    record AuthorizedPayment(String subscriptionId, String externalReference, String paymentStatus) {
        public boolean isApproved() {
            return "approved".equalsIgnoreCase(paymentStatus);
        }
    }
}
