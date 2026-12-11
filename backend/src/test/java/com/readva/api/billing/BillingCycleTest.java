package com.readva.api.billing;

import static org.assertj.core.api.Assertions.assertThat;

import com.readva.api.billing.domain.BillingCycle;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class BillingCycleTest {
    private static final BigDecimal MONTHLY_PRICE = new BigDecimal("9.90");

    @Test
    void offersMonthlyQuarterlySemiannualAndAnnualBilling() {
        assertThat(BillingCycle.values()).containsExactly(
                BillingCycle.MONTHLY,
                BillingCycle.QUARTERLY,
                BillingCycle.SEMIANNUAL,
                BillingCycle.ANNUAL);
    }

    @Test
    void calculatesTheAmountForEachCycleFromTheConfiguredMonthlyPrice() {
        assertThat(BillingCycle.MONTHLY.amountFor(MONTHLY_PRICE)).isEqualByComparingTo("9.90");
        assertThat(BillingCycle.QUARTERLY.amountFor(MONTHLY_PRICE)).isEqualByComparingTo("29.70");
        assertThat(BillingCycle.SEMIANNUAL.amountFor(MONTHLY_PRICE)).isEqualByComparingTo("59.40");
        assertThat(BillingCycle.ANNUAL.amountFor(MONTHLY_PRICE)).isEqualByComparingTo("118.80");
    }
}
