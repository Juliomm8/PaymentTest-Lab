package com.paymenttestlab.commissions;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {
    @Mock
    private CommissionRateProvider rateProvider;

    private CommissionService service;

    @BeforeEach
    void configuraServicioReal() {
        service = new CommissionService(rateProvider);
    }

    @ParameterizedTest(name = "calcula la comisión de {0} con tasa {1}")
    @CsvSource({
            "50.00, 0.02, 1.00",
            "200.00, 0.015, 3.00",
            "600.00, 0.01, 6.00"
    })
    void calculaLaComisionSobreElMontoTotal(String textoMonto, String textoTasa, String textoComisionEsperada) {
        BigDecimal amount = new BigDecimal(textoMonto);
        BigDecimal rate = new BigDecimal(textoTasa);
        BigDecimal expectedCommission = new BigDecimal(textoComisionEsperada);
        when(rateProvider.rateFor(amount)).thenReturn(rate);

        BigDecimal actualCommission = service.calculateCommission(amount);

        assertEquals(0, actualCommission.compareTo(expectedCommission));
        verify(rateProvider, times(1)).rateFor(amount);
        verifyNoMoreInteractions(rateProvider);
    }

    @ParameterizedTest(name = "redondea {0} a {1} con HALF_UP")
    @CsvSource({
            "0.24, 0.00",
            "0.25, 0.01"
    })
    void redondeaLaComisionConHalfUp(String textoMonto, String textoComisionEsperada) {
        BigDecimal amount = new BigDecimal(textoMonto);
        BigDecimal expectedCommission = new BigDecimal(textoComisionEsperada);
        when(rateProvider.rateFor(amount)).thenReturn(new BigDecimal("0.02"));

        BigDecimal actualCommission = service.calculateCommission(amount);

        assertEquals(0, actualCommission.compareTo(expectedCommission));
        verify(rateProvider, times(1)).rateFor(amount);
        verifyNoMoreInteractions(rateProvider);
    }

    @Test
    void aceptaElMontoCeroYDevuelveComisionCero() {
        BigDecimal amount = new BigDecimal("0.00");
        when(rateProvider.rateFor(amount)).thenReturn(new BigDecimal("0.02"));

        BigDecimal actualCommission = service.calculateCommission(amount);

        assertEquals(0, actualCommission.compareTo(new BigDecimal("0.00")));
        verify(rateProvider, times(1)).rateFor(amount);
        verifyNoMoreInteractions(rateProvider);
    }

    @Test
    void rechazaUnMontoNegativoSinConsultarAlProveedor() {
        BigDecimal amount = new BigDecimal("-0.01");

        assertThrows(IllegalArgumentException.class, () -> service.calculateCommission(amount));

        verifyNoInteractions(rateProvider);
    }

    @Test
    void rechazaUnMontoNuloSinConsultarAlProveedor() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateCommission(null));

        verifyNoInteractions(rateProvider);
    }
}
