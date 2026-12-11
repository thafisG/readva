package com.readva.api.billing;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.readva.api.billing.application.PaymentWebhookEventStore;
import com.readva.api.billing.application.PaymentWebhookService;
import com.readva.api.billing.application.SubscriptionPaymentProvider;
import com.readva.api.billing.application.SubscriptionStateUpdater;
import com.readva.api.billing.domain.PaymentWebhookEvent;
import com.readva.api.billing.domain.ProviderSubscriptionState;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentWebhookServiceTest {
    @Mock private SubscriptionPaymentProvider provider;
    @Mock private PaymentWebhookEventStore eventStore;
    @Mock private SubscriptionStateUpdater updater;

    private PaymentWebhookService service;
    private final UUID readerId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        service = new PaymentWebhookService(provider, eventStore, updater);
        when(provider.name()).thenReturn("MERCADO_PAGO");
        when(eventStore.begin(eq("MERCADO_PAGO"), any(), any(), any()))
                .thenReturn(Optional.of(PaymentWebhookEvent.received(
                        "MERCADO_PAGO", "subscription_authorized_payment:event-1", "subscription_authorized_payment",
                        "invoice-1", Instant.now())));
    }

    @Test
    void doesNotGrantAccessForPendingOrRejectedInvoices() {
        when(provider.isValidWebhookSignature("signature", "request", "invoice-1")).thenReturn(true);
        when(provider.fetchAuthorizedPayment("invoice-1"))
                .thenReturn(Optional.of(new SubscriptionPaymentProvider.AuthorizedPayment(
                        "subscription-1", readerId.toString(), "pending")));

        service.handle(notification("subscription_authorized_payment"));

        verify(provider, never()).fetchSubscription(any());
        verify(updater, never()).apply(any(), any());
    }

    @Test
    void onlyAppliesSubscriptionAfterApprovedInvoiceWithMatchingReference() {
        when(provider.isValidWebhookSignature("signature", "request", "invoice-1")).thenReturn(true);
        when(provider.fetchAuthorizedPayment("invoice-1"))
                .thenReturn(Optional.of(new SubscriptionPaymentProvider.AuthorizedPayment(
                        "subscription-1", readerId.toString(), "approved")));
        ProviderSubscriptionState state = new ProviderSubscriptionState(
                "subscription-1", readerId.toString(), ProviderSubscriptionState.Status.AUTHORIZED,
                Instant.now().plusSeconds(86400));
        when(provider.fetchSubscription("subscription-1")).thenReturn(Optional.of(state));

        service.handle(notification("subscription_authorized_payment"));

        verify(updater).apply("MERCADO_PAGO", state);
    }

    @Test
    void preapprovalAuthorizationAloneDoesNotGrantAccess() {
        ProviderSubscriptionState authorized = new ProviderSubscriptionState(
                "subscription-1", readerId.toString(), ProviderSubscriptionState.Status.AUTHORIZED,
                Instant.now().plusSeconds(86400));
        when(provider.isValidWebhookSignature("signature", "request", "subscription-1")).thenReturn(true);
        when(provider.fetchSubscription("subscription-1")).thenReturn(Optional.of(authorized));

        service.handle(notification("subscription_preapproval", "subscription-1"));

        verify(updater, never()).apply(any(), any());
    }

    private PaymentWebhookService.Notification notification(String topic) {
        return notification(topic, "invoice-1");
    }

    private PaymentWebhookService.Notification notification(String topic, String dataId) {
        return new PaymentWebhookService.Notification(topic, "event-1", dataId, "request", "signature");
    }
}
