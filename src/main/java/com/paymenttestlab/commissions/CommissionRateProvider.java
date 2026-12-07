package com.paymenttestlab.commissions;

import java.math.BigDecimal;

/**
 * Provee la tasa para un monto previamente validado, no nulo y no negativo.
 * {@link CommissionService} valida la entrada antes de invocar este proveedor.
 */
public interface CommissionRateProvider {
    /**
     * Obtiene la tasa aplicable al monto validado.
     *
     * @param amount monto no nulo y no negativo
     * @return tasa aplicable expresada como {@link BigDecimal}
     */
    BigDecimal rateFor(BigDecimal amount);
}
