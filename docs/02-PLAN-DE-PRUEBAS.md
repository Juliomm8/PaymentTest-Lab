# Plan de pruebas y cobertura de la rúbrica

**No hay pruebas funcionales A/B/C implementadas todavía.** Esta matriz define qué probar y qué evidencia guardar al terminar cada fase.

## A — Pruebas unitarias y mutation testing (3,5 puntos)

**Tramo 1 / borde 100,00 USD:** `99.99`, `100.00`, `100.01`.
**Tramo 2 / borde 500,00 USD:** `499.99`, `500.00`, `500.01`.
**Extremo inicial:** `0.00`, `0.01`.
**Valores inválidos:** `-0.01`, `null`.
**Redondeo:** `0.24 × 2% = 0.0048 => 0.00`; `0.25 × 2% = 0.005 => 0.01` (HALF_UP).

Para cada caso, verificar la comisión exacta con `BigDecimal.compareTo()` / `isEqualByComparingTo`, no números en punto flotante. Separar **Arrange, Act, Assert** y asignar nombres en español que describan comportamiento. Ejecutar PIT; anotar mutantes supervivientes; crear nuevas pruebas hasta poder justificar los cambios.

**Evidencia:** salida JUnit, captura del reporte HTML de PIT, breve análisis de mutantes iniciales y pruebas nuevas.

## B — Integración con BD (3 puntos)

**Intervalo inclusivo:** inicio `2026-12-01T10:00:00`, fin `2026-12-05T18:00:00`.

| Registro | Fecha | ¿Debe devolverse? |
|---|---|---|
| T0 | 2026-12-01 09:59:59 | No, antes |
| T1 | 2026-12-01 10:00:00 | Sí, inicio exacto |
| T2 | 2026-12-03 12:00:00 | Sí, interior |
| T3 | 2026-12-05 18:00:00 | Sí, fin exacto |
| T4 | 2026-12-05 18:00:01 | No, después |

La **misma batería de casos y resultados esperados** se ejecutará con H2 y PostgreSQL. Usar `@DataJpaTest`, insertar datos en cada prueba y aislarlos para evitar contaminación. PostgreSQL se iniciará con Testcontainers.

**Evidencia:** capturas de ambas ejecuciones en verde y comparación explícita H2 vs PostgreSQL (motor, tipos, aislamiento y diferencias observadas sin inventarlas).

## C — Pact y WireMock (2,5 puntos)

| Escenario | Contrato Pact | WireMock | Expectativa consumidor |
|---|---|---|---|
| Éxito | 200 + `authorizationId`, `status=APPROVED` | 200 con cuerpo JSON | Interpreta autorizacion |
| Rechazo | 422 + `code`, `message` | 422 con cuerpo JSON | Maneja rechazo de forma controlada |

**Evidencia:** Pact generado por el consumidor, pruebas Pact aprobadas, dos pruebas WireMock aprobadas, explicación de los pasos de verificación del proveedor (no afirmar verificación real si no existe proveedor).

## Entrega reproducible (1 punto)

- [ ] Una ejecución final de `mvn clean verify pitest:mutationCoverage` aprobada (requiere Docker).
- [ ] README claro con prerequisitos, comandos y rutas de reportes.
- [ ] Capturas auténticas y legibles en `evidencias/`.
- [ ] Análisis de mutantes y diferencias H2/Postgres.
- [ ] Declaración de IA: herramienta, uso y decisiones/cambios propios.
- [ ] ZIP abre y compila en el equipo del estudiante.
