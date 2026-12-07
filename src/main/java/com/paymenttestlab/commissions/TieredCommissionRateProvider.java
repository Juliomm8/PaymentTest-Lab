package com.paymenttestlab.commissions;

import java.math.BigDecimal;

/** Selecciona la tasa por tramos para montos validados previamente por {@link CommissionService}. */
public class TieredCommissionRateProvider implements CommissionRateProvider {
    private static final BigDecimal FIRST_TIER_MAX = new BigDecimal("100.00");
    private static final BigDecimal SECOND_TIER_MAX = new BigDecimal("500.00");
    private static final BigDecimal FIRST_TIER_RATE = new BigDecimal("0.02");
    private static final BigDecimal SECOND_TIER_RATE = new BigDecimal("0.015");
    private static final BigDecimal THIRD_TIER_RATE = new BigDecimal("0.01");

    @Override
    public BigDecimal rateFor(BigDecimal amount) {
        if (amount.compareTo(FIRST_TIER_MAX) <= 0) {
            return FIRST_TIER_RATE;
        }
        if (amount.compareTo(SECOND_TIER_MAX) <= 0) {
            return SECOND_TIER_RATE;
        }
        return THIRD_TIER_RATE;
    }
}
