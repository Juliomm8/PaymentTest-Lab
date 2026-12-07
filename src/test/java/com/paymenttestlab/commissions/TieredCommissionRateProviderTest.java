package com.paymenttestlab.commissions;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TieredCommissionRateProviderTest {
    private final TieredCommissionRateProvider provider = new TieredCommissionRateProvider();

    @ParameterizedTest(name = "el monto {0} corresponde a una tasa de {1}")
    @CsvSource({
            "0.00, 0.02",
            "0.01, 0.02",
            "99.99, 0.02",
            "100.00, 0.02",
            "100.01, 0.015",
            "499.99, 0.015",
            "500.00, 0.015",
            "500.01, 0.01"
    })
    void seleccionaLaTasaCorrespondienteAlTramo(String textoMonto, String textoTasaEsperada) {
        BigDecimal amount = new BigDecimal(textoMonto);
        BigDecimal expectedRate = new BigDecimal(textoTasaEsperada);

        BigDecimal actualRate = provider.rateFor(amount);

        assertEquals(0, actualRate.compareTo(expectedRate),
                "La tasa debe corresponder al tramo del monto " + textoMonto);
    }
}
