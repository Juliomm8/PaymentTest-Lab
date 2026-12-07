package com.paymenttestlab.transactions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

abstract class TransactionRepositoryTestSupport {
    protected static final LocalDateTime START = LocalDateTime.parse("2026-12-01T10:00:00");
    protected static final LocalDateTime END = LocalDateTime.parse("2026-12-05T18:00:00");

    @Autowired
    protected TransactionRepository repository;

    protected Transaction t0;
    protected Transaction t1;
    protected Transaction t2;
    protected Transaction t3;
    protected Transaction t4;

    @BeforeEach
    void preparaTransaccionesEnOrdenNoCronologico() {
        repository.deleteAll();

        t3 = repository.save(new Transaction(
                LocalDateTime.parse("2026-12-05T18:00:00"), new BigDecimal("75.25")));
        t0 = repository.save(new Transaction(
                LocalDateTime.parse("2026-12-01T09:59:59"), new BigDecimal("10.00")));
        t2 = repository.save(new Transaction(
                LocalDateTime.parse("2026-12-03T12:00:00"), new BigDecimal("45.50")));
        t4 = repository.save(new Transaction(
                LocalDateTime.parse("2026-12-05T18:00:01"), new BigDecimal("90.00")));
        t1 = repository.save(new Transaction(
                LocalDateTime.parse("2026-12-01T10:00:00"), new BigDecimal("25.00")));
        repository.flush();
    }

    @Test
    void devuelveSoloLasTransaccionesDentroDelIntervalo() {
        List<Transaction> result = repository.findByOccurredAtBetweenOrderByOccurredAtAsc(START, END);

        assertEquals(List.of(t1.getOccurredAt(), t2.getOccurredAt(), t3.getOccurredAt()),
                result.stream().map(Transaction::getOccurredAt).toList());
    }

    @Test
    void incluyeLaTransaccionSituadaEnLaFechaInicial() {
        List<Long> resultIds = buscarIds(START, END);

        assertTrue(resultIds.contains(t1.getId()));
    }

    @Test
    void incluyeLaTransaccionSituadaEnLaFechaFinal() {
        List<Long> resultIds = buscarIds(START, END);

        assertTrue(resultIds.contains(t3.getId()));
    }

    @Test
    void excluyeLasTransaccionesInmediatamenteAnterioresYPosteriores() {
        List<Long> resultIds = buscarIds(START, END);

        assertFalse(resultIds.contains(t0.getId()));
        assertFalse(resultIds.contains(t4.getId()));
    }

    @Test
    void devuelveLosRegistrosEnOrdenCronologico() {
        List<LocalDateTime> resultDates = repository.findByOccurredAtBetweenOrderByOccurredAtAsc(START, END)
                .stream()
                .map(Transaction::getOccurredAt)
                .toList();

        assertEquals(List.of(t1.getOccurredAt(), t2.getOccurredAt(), t3.getOccurredAt()), resultDates);
    }

    @Test
    void devuelveLosIdentificadoresDeLasTransaccionesEsperadas() {
        List<Long> resultIds = buscarIds(START, END);

        assertEquals(List.of(t1.getId(), t2.getId(), t3.getId()), resultIds);
    }

    @Test
    void devuelveUnaListaVaciaCuandoNoHayCoincidencias() {
        LocalDateTime noMatchesStart = LocalDateTime.parse("2026-12-10T00:00:00");
        LocalDateTime noMatchesEnd = LocalDateTime.parse("2026-12-11T00:00:00");

        assertTrue(repository.findByOccurredAtBetweenOrderByOccurredAtAsc(noMatchesStart, noMatchesEnd).isEmpty());
    }

    @Test
    void devuelveUnaListaVaciaCuandoLaFechaInicialEsPosteriorALaFinal() {
        assertTrue(repository.findByOccurredAtBetweenOrderByOccurredAtAsc(END, START).isEmpty());
    }

    private List<Long> buscarIds(LocalDateTime start, LocalDateTime end) {
        return repository.findByOccurredAtBetweenOrderByOccurredAtAsc(start, end)
                .stream()
                .map(Transaction::getId)
                .toList();
    }
}
