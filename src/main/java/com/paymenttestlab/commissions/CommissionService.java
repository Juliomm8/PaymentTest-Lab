package com.paymenttestlab.commissions;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CommissionService {
    private final CommissionRateProvider rateProvider;

    public CommissionService(CommissionRateProvider rateProvider) {
        this.rateProvider = rateProvider;
    }

    public BigDecimal calculateCommission(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("El monto no puede ser null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo");
        }

        BigDecimal rate = rateProvider.rateFor(amount);
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
