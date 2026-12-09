package com.readva.api.billing;

import static org.assertj.core.api.Assertions.assertThat;

import com.readva.api.billing.domain.ProviderSubscriptionState;
import com.readva.api.billing.domain.ProviderSubscriptionState.Status;
import com.readva.api.billing.domain.ReaderSubscription;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReaderSubscriptionTest {
    private static final Instant NOW = Instant.parse("2026-12-09T12:00:00Z");
    private final UUID readerId = UUID.randomUUID();

    private ReaderSubscription withCheckout() {
        ReaderSubscription s = ReaderSubscription.inactive(readerId, NOW);
        s.registerCheckout("MERCADO_PAGO", "sub-1", NOW);
        return s;
    }

    private ProviderSubscriptionState state(Status status, Instant next) {
        return new ProviderSubscriptionState("sub-1", readerId.toString(), status, next);
    }

    @Test
    void checkoutAloneNeverGrantsAccess() {
        assertThat(withCheckout().grantsAccessAt(NOW)).isFalse();
    }

    @Test
    void authorizedWithFutureDateActivatesPlus() {
        ReaderSubscription s = withCheckout();
        Instant next = NOW.plus(Duration.ofDays(30));
        assertThat(s.applyProviderState(state(Status.AUTHORIZED, next), NOW)).isTrue();
        assertThat(s.isActiveAt(NOW)).isTrue();
        assertThat(s.getCurrentPeriodEndsAt()).isEqualTo(next);
    }

    @Test
    void authorizedWithoutFutureDateDoesNotActivate() {
        ReaderSubscription s = withCheckout();
        assertThat(s.applyProviderState(state(Status.AUTHORIZED, null), NOW)).isFalse();
        assertThat(s.applyProviderState(state(Status.AUTHORIZED, NOW.minusSeconds(1)), NOW)).isFalse();
        assertThat(s.grantsAccessAt(NOW)).isFalse();
    }

    @Test
    void pendingChangesNothing() {
        assertThat(withCheckout().applyProviderState(state(Status.PENDING, null), NOW)).isFalse();
    }

    @Test
    void cancelledKeepsAccessUntilPaidPeriodEnds() {
        ReaderSubscription s = withCheckout();
        Instant end = NOW.plus(Duration.ofDays(10));
        s.applyProviderState(state(Status.AUTHORIZED, end), NOW);
        s.applyProviderState(state(Status.CANCELLED, null), NOW);
        assertThat(s.getStatus()).isEqualTo("CANCELED");
        assertThat(s.grantsAccessAt(NOW)).isTrue();
        assertThat(s.grantsAccessAt(end.plusSeconds(1))).isFalse();
        assertThat(s.isActiveAt(NOW)).isFalse();
    }

    @Test
    void pausedRemovesAccessAndAuthorizedRestoresIt() {
        ReaderSubscription s = withCheckout();
        Instant end = NOW.plus(Duration.ofDays(30));
        s.applyProviderState(state(Status.AUTHORIZED, end), NOW);
        s.applyProviderState(state(Status.PAUSED, null), NOW);
        assertThat(s.grantsAccessAt(NOW)).isFalse();
        s.applyProviderState(state(Status.AUTHORIZED, end), NOW);
        assertThat(s.grantsAccessAt(NOW)).isTrue();
    }

    @Test
    void sameStateTwiceIsIdempotent() {
        ReaderSubscription s = withCheckout();
        s.applyProviderState(state(Status.CANCELLED, null), NOW);
        assertThat(s.applyProviderState(state(Status.CANCELLED, null), NOW)).isFalse();
    }
}
