package com.readva.api.billing.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Ciclos mensais permitidos para a assinatura Readva Plus. */
public enum BillingCycle {
    MONTHLY(1, "Mensal"),
    QUARTERLY(3, "A cada 3 meses"),
    SEMIANNUAL(6, "A cada 6 meses"),
    ANNUAL(12, "Anual");

    private final int months;
    private final String label;

    BillingCycle(int months, String label) {
        this.months = months;
        this.label = label;
    }

    public int months() {
        return months;
    }

    public String label() {
        return label;
    }

    public BigDecimal amountFor(BigDecimal monthlyAmount) {
        return monthlyAmount.multiply(BigDecimal.valueOf(months)).setScale(2, RoundingMode.HALF_UP);
    }
}
