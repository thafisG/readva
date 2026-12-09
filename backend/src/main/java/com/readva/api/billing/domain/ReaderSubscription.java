package com.readva.api.billing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reader_subscription")
public class ReaderSubscription {
    @Id
    @Column(name = "reader_id")
    private UUID readerId;

    @Column(name = "plan_code", nullable = false, length = 20)
    private String planCode;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 40)
    private String provider;

    @Column(name = "provider_customer_id", length = 160)
    private String providerCustomerId;

    @Column(name = "provider_subscription_id", length = 160)
    private String providerSubscriptionId;

    @Column(name = "current_period_ends_at")
    private Instant currentPeriodEndsAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ReaderSubscription() {}

    public static ReaderSubscription inactive(UUID readerId, Instant now) {
        ReaderSubscription subscription = new ReaderSubscription();
        subscription.readerId = readerId;
        subscription.planCode = "FREE";
        subscription.status = "INACTIVE";
        subscription.updatedAt = now;
        return subscription;
    }

    /** Guarda o id da assinatura criada no provedor. Não libera nenhum acesso. */
    public void registerCheckout(String provider, String providerSubscriptionId, Instant now) {
        this.provider = provider;
        this.providerSubscriptionId = providerSubscriptionId;
        this.updatedAt = now;
    }

    /**
     * Aplica o estado confirmado pelo provedor. Retorna true se algo mudou.
     * A validade só avança com data futura informada pelo provedor.
     */
    public boolean applyProviderState(ProviderSubscriptionState state, Instant now) {
        switch (state.status()) {
            case AUTHORIZED -> {
                Instant next = state.nextPaymentDate();
                if (next == null || !next.isAfter(now)) {
                    return false;
                }
                this.planCode = "PLUS";
                this.status = "ACTIVE";
                this.currentPeriodEndsAt = next;
            }
            case PAUSED -> {
                if (!"ACTIVE".equals(this.status)) {
                    return false;
                }
                this.status = "PAST_DUE";
            }
            case CANCELLED -> {
                if ("CANCELED".equals(this.status)) {
                    return false;
                }
                this.status = "CANCELED"; // mantém currentPeriodEndsAt já pago
            }
            case PENDING, UNKNOWN -> {
                return false;
            }
        }
        this.updatedAt = now;
        return true;
    }

    /** Assinatura renovando normalmente. */
    public boolean isActiveAt(Instant now) {
        return "PLUS".equals(planCode)
                && "ACTIVE".equals(status)
                && currentPeriodEndsAt != null
                && currentPeriodEndsAt.isAfter(now);
    }

    /** Acesso premium: ativa, ou cancelada mas ainda dentro do período pago. */
    public boolean grantsAccessAt(Instant now) {
        return "PLUS".equals(planCode)
                && ("ACTIVE".equals(status) || "CANCELED".equals(status))
                && currentPeriodEndsAt != null
                && currentPeriodEndsAt.isAfter(now);
    }

    public UUID getReaderId() { return readerId; }
    public String getPlanCode() { return planCode; }
    public String getStatus() { return status; }
    public String getProvider() { return provider; }
    public String getProviderSubscriptionId() { return providerSubscriptionId; }
    public Instant getCurrentPeriodEndsAt() { return currentPeriodEndsAt; }
}
