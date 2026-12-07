# Plan de pruebas y cobertura de la rúbrica

**Los ejercicios A, B y C están implementados y verificados mediante sus pruebas.** Esta matriz registra los casos y resultados observados. No se ha ejecutado verificación del proveedor Pact porque no hay un proveedor disponible.

## A — Pruebas unitarias y mutation testing (3,5 puntos, implementado)

**Tramo 1 / borde 100,00 USD:** `99.99`, `100.00`, `100.01`.
**Tramo 2 / borde 500,00 USD:** `499.99`, `500.00`, `500.01`.
**Extremo inicial:** `0.00`, `0.01`.
**Valores inválidos:** `-0.01`, `null`.
**Redondeo:** `0.24 × 2% = 0.0048 => 0.00`; `0.25 × 2% = 0.005 => 0.01` (HALF_UP).

Las pruebas de `TieredCommissionRateProvider` verifican la tasa seleccionada para cada monto con `BigDecimal.compareTo()`. Las pruebas de `CommissionService` verifican el cálculo final de la comisión también con `BigDecimal.compareTo()`, sin números en punto flotante. Separar **Arrange, Act, Assert**, usar nombres en español que describan el comportamiento y ejecutar PIT para analizar y justificar cualquier mutante superviviente.

**Pruebas implementadas:** `TieredCommissionRateProviderTest` verifica los ocho montos de la tabla de tramos. `CommissionServiceTest` verifica 50.00, 200.00 y 600.00; los dos casos de redondeo HALF_UP; monto cero; rechazo de -0.01 y `null`; además verifica la llamada única al proveedor y que no se le consulte para montos inválidos.

**Resultado observado:** `mvn clean test` aprobó las 17 pruebas del proyecto (16 ejecuciones del Ejercicio A y 1 de contexto Spring). `mvn pitest:mutationCoverage` generó 11 mutantes y eliminó los 11 (100 %); hubo 0 supervivientes, 0 sin cobertura y 0 equivalentes. La cobertura de líneas de las clases mutadas fue 20/20 (100 %). Mutó `TieredCommissionRateProvider.rateFor` y `CommissionService.calculateCommission`: 3 mutantes de límites condicionales, 4 de retorno nulo y 4 de negación condicional; todos fueron eliminados por las pruebas de tramos, validación y cálculo.

El informe HTML incluido está en `evidencias/ejercicio-a/informe-pit/index.html` y el XML en `evidencias/ejercicio-a/informe-pit/mutations.xml`. Las siete capturas existentes están enumeradas en `evidencias/ejercicio-a/README.md`: `02-pruebas-mockito.png` muestra `@Mock`, la inyección en el servicio real y ocho pruebas aprobadas, sin mostrar llamadas a `verify`; `05-pruebas-limites.png` permite leer los ocho montos parametrizados y el resultado de ocho pruebas aprobadas.

## B — Integración con BD (3 puntos, implementado y verificado)

**Intervalo inclusivo:** inicio `2026-12-01T10:00:00`, fin `2026-12-05T18:00:00`.

| Registro | Fecha | ¿Debe devolverse? |
|---|---|---|
| T0 | 2026-12-01 09:59:59 | No, antes |
| T1 | 2026-12-01 10:00:00 | Sí, inicio exacto |
| T2 | 2026-12-03 12:00:00 | Sí, interior |
| T3 | 2026-12-05 18:00:00 | Sí, fin exacto |
| T4 | 2026-12-05 18:00:01 | No, después |

La **misma batería de ocho casos y resultados esperados** se ejecuta en ambos motores mediante los métodos heredados de `TransactionRepositoryTestSupport`. `TransactionRepositoryH2Test` usa `@DataJpaTest` y H2 en memoria; `TransactionRepositoryPostgresIT` usa `@DataJpaTest`, Testcontainers, `@Container`, `@DynamicPropertySource` y PostgreSQL 16 real. Cada prueba prepara los cinco registros en orden no cronológico y se aísla mediante la transacción de `@DataJpaTest`.

**Resultados observados en los reportes XML:**

| Ejecución | Casos | Resultado |
|---|---:|---|
| `TransactionRepositoryH2Test` con H2 | 8 | 8 aprobadas; 0 fallos, 0 errores, 0 omitidas |
| `TransactionRepositoryPostgresIT` con PostgreSQL/Testcontainers | 8 | 8 aprobadas; 0 fallos, 0 errores, 0 omitidas |
| `mvn clean verify` | 33 | 25 Surefire (16 de A, 8 de H2 y 1 de contexto Spring) + 8 Failsafe; 0 fallos, 0 errores, 0 omitidas |

La imagen configurada para Testcontainers es `postgres:16-alpine`. Los XML confirman los resultados y conteos, pero no registran el parche exacto del servidor PostgreSQL. La captura 08 muestra ocho resultados cuyo resumen identifica H2, aunque el comando visible menciona PostgresIT y verify; por esa discrepancia no demuestra por sí sola qué motor generó la salida. El XML de Surefire confirma H2 y el XML de Failsafe confirma PostgreSQL. Las capturas y sus límites se explican en el [README de evidencias B](../evidencias/ejercicio-b/README.md).

### Diferencias entre H2 y PostgreSQL

| Aspecto | H2 | PostgreSQL con Testcontainers |
|---|---|---|
| Tipo de ejecución | Base embebida en memoria, iniciada para el contexto de prueba. | Servidor PostgreSQL real dentro de un contenedor Docker. |
| Motor y dialecto | Ejecuta las consultas con el motor y dialecto de H2. | Ejecuta las consultas con el motor y dialecto propios de PostgreSQL. |
| Conexión | Spring configura la conexión local de pruebas. | `@DynamicPropertySource` obtiene URL JDBC, usuario y contraseña del contenedor. |
| Ciclo de vida | La base temporal se crea y se descarta con el contexto de prueba. | Testcontainers inicia y detiene el contenedor; requiere Docker operativo. |
| Qué permite comprobar | Verificación rápida de mapeos JPA y comportamiento de la consulta. | Comprobación adicional sobre el motor PostgreSQL real, evitando asumir que H2 reproduce todas sus particularidades. |

La misma batería de ocho escenarios pasó en ambos motores. No se observaron diferencias de resultado en los casos probados; la ejecución en PostgreSQL aporta una comprobación adicional de compatibilidad con ese motor, no una afirmación de que H2 y PostgreSQL sean idénticos.

## C — Pact y WireMock (2,5 puntos, implementado y verificado)

| Escenario | Interacción Pact V3 | Prueba WireMock | Resultado verificado |
|---|---|---|---|
| Autorización | `TX-001`, `120.00 USD` → HTTP 200, `AUTH-001`, `APPROVED` | Verifica POST, ruta, Content-Type y JSON; devuelve la respuesta 200 | El cliente deserializa `PaymentAuthorizationResponse` |
| Rechazo | `TX-002`, `120.00 USD` → HTTP 422, `PAYMENT_DECLINED`, `Pago rechazado` | Verifica POST, ruta, Content-Type y JSON; devuelve la respuesta 422 | Lanza `PaymentDeclinedException` con código y mensaje conservados |

`PaymentGatewayClientPactTest` usa el cliente real contra el MockServer de Pact y registra ambas interacciones en un mismo contrato V3. `PaymentGatewayClientWireMockTest` implementa dos pruebas independientes en puerto dinámico. El contrato generado automáticamente se conserva en [`evidencias/ejercicio-c/contratos/PaymentTestLab-PaymentGatewayProvider.json`](../evidencias/ejercicio-c/contratos/PaymentTestLab-PaymentGatewayProvider.json). La configuración fija la ruta mediante `pact.rootDir` en Surefire.

**Resultados observados:** los XML actuales registran 3 pruebas C aprobadas (1 Pact y 2 WireMock); Surefire registró 28 pruebas y Failsafe 8, para 36 en `mvn clean verify`, con 0 fallos, 0 errores y 0 omitidas. El desglose de Surefire es 16 de A, 8 de H2, 1 de contexto Spring y 3 de C; Failsafe registra 8 pruebas de PostgreSQL/Testcontainers. En una ejecución PIT documentada, `mvn clean verify pitest:mutationCoverage` terminó en BUILD SUCCESS y PIT eliminó 11/11 mutantes del Ejercicio A.

**Cómo se verificaría el proveedor cuando exista:** el proyecto proveedor cargaría el contrato JSON generado por el consumidor, prepararía los estados de proveedor declarados para TX-001 y TX-002, iniciaría su endpoint real y ejecutaría el verificador Pact contra ese endpoint. El resultado debería comprobar que las respuestas reales cumplen los estados, códigos HTTP y cuerpos definidos en el contrato. Este procedimiento está descrito, pero **no se ejecutó**, porque el repositorio no contiene un proveedor ni un endpoint real. No debe confundirse la prueba Pact Consumer con una verificación de proveedor.

Los cinco PNG están presentes y se describen en [`evidencias/ejercicio-c/README.md`](../evidencias/ejercicio-c/README.md). La captura 11 muestra `PaymentGatewayClientPactTest` con 1 prueba aprobada y `BUILD SUCCESS`; 12 y 13 muestran las interacciones aprobada y rechazada; 14 muestra 2 pruebas WireMock aprobadas; 15 muestra `mvn clean verify`, las 8 pruebas Failsafe aprobadas y `BUILD SUCCESS`. La captura 15 no muestra el resumen de Surefire ni el total 36, que sí constan en los XML actuales.

## Entrega reproducible (1 punto)

- [x] `mvn clean verify` ejecuta la suite completa: 36 pruebas Surefire/Failsafe, con Docker activo para PostgreSQL.
- [x] `mvn clean verify pitest:mutationCoverage` ejecuta la validación integral y el análisis PIT.
- [x] README con JDK, Maven, Docker, comandos y ubicación de reportes.
- [x] Capturas de A, B y C; informe PIT HTML/XML y contrato Pact JSON.
- [x] Análisis de los 11 mutantes eliminados y comparación H2/PostgreSQL.
- [x] Declaración de ChatGPT y Codex, su uso y las decisiones revisadas por criterio propio.
- [x] Limitaciones declaradas: no hay proveedor real para ejecutar la verificación Pact del lado proveedor.
