# PaymentTest Lab — Estrategia de Pruebas (UDLA)

> **Estado de entrega: completo — Ejercicios A, B y C implementados y verificados.**
> Las pruebas de C verifican el consumidor con Pact y WireMock; no existe un proveedor real para verificar.
> Los tres ejercicios se mantienen separados por responsabilidad dentro de un único proyecto Maven.

## Objetivo

Reunir en un único proyecto Java tres ejercicios independientes:

- **A / Comisiones:** implementado con tasas por tramos, validación monetaria, redondeo y pruebas JUnit 5/Mockito/PIT.
- **B / Transacciones:** implementado con `TransactionRepository`; la misma batería `@DataJpaTest` pasa en H2 y PostgreSQL real mediante Testcontainers.
- **C / Contratos:** cliente HTTP para `POST /payments/authorize`, contrato de consumidor Pact con éxito y rechazo, y dos simulaciones WireMock. No se conecta a una pasarela ni se afirma que un proveedor real haya verificado el contrato.

## Organización

```
PaymentTest-Lab-Fase1/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/paymenttestlab/
│   │   │   ├── PaymentTestLabApplication.java
│   │   │   ├── commissions/
│   │   │   │   ├── CommissionRateProvider.java
│   │   │   │   ├── TieredCommissionRateProvider.java
│   │   │   │   └── CommissionService.java
│   │   │   ├── transactions/
│   │   │   │   ├── Transaction.java
│   │   │   │   └── TransactionRepository.java
│   │   │   └── payments/
│   │   └── resources/application.yml
│   └── test/java/com/paymenttestlab/
│       ├── PaymentTestLabApplicationTest.java
│       ├── commissions/
│       │   ├── TieredCommissionRateProviderTest.java
│       │   └── CommissionServiceTest.java
│       ├── transactions/
│       │   ├── TransactionRepositoryTestSupport.java
│       │   ├── TransactionRepositoryH2Test.java
│       │   └── TransactionRepositoryPostgresIT.java
│       └── payments/
├── docs/
│   ├── 01-DISENO-TECNICO.md
│   ├── 02-PLAN-DE-PRUEBAS.md
│   ├── 03-EVIDENCIAS-Y-ENTREGA.md
│   └── 04-INCIDENCIAS-Y-RESOLUCIONES.md
└── evidencias/
    ├── ejercicio-a/
    ├── ejercicio-b/
    └── ejercicio-c/
        ├── 11-pact-consumer.png
        ├── 12-contrato-pact-aprobado.png
        ├── 13-contrato-pact-rechazado.png
        ├── 14-pruebas-wiremock.png
        ├── 15-validacion-integral.png
        ├── README.md
        └── contratos/PaymentTestLab-PaymentGatewayProvider.json
```

## Requisitos previos

1. **JDK 17** (comprueba con `java -version`).
2. **Apache Maven 3.10.0** (comprueba con `mvn -version`).
3. **Docker Desktop**, con motor activo, para las pruebas de PostgreSQL/Testcontainers del Ejercicio B (`docker info`).
4. **VS Code** con Extension Pack for Java, o IntelliJ IDEA (opcional, para editar).
5. Conexión a internet en la primera ejecución para descargar dependencias Maven.

> Docker no es necesario para ejecutar el Ejercicio A. Se requiere para las pruebas de PostgreSQL con Testcontainers del Ejercicio B.

## Cómo abrir el proyecto

1. Descomprime el ZIP.
2. En VS Code elige **Archivo > Abrir carpeta** y selecciona la carpeta que contiene `pom.xml`.
3. Abre una terminal de VS Code en esa carpeta.
4. Ejecuta:

```bash
java -version
mvn -version
mvn clean verify
```

Los XML actuales de `mvn clean verify` registran 36 pruebas: 28 con Surefire (16 del Ejercicio A, 8 de H2, 1 de contexto Spring y 3 de C) y 8 con Failsafe en PostgreSQL, sin fallos, errores ni omisiones. En una ejecución PIT anterior documentada, `mvn clean verify pitest:mutationCoverage` terminó en BUILD SUCCESS y PIT eliminó los 11 mutantes del Ejercicio A.

## Ejercicio A implementado

El paquete `com.paymenttestlab.commissions` separa estas responsabilidades:

- `CommissionRateProvider.rateFor(BigDecimal amount)` define el contrato para obtener la tasa. El monto debe llegar previamente validado, no nulo y no negativo.
- `TieredCommissionRateProvider` selecciona 2 % para montos hasta 100.00, 1,5 % para montos mayores a 100.00 y hasta 500.00, y 1 % para montos mayores a 500.00. Usa `BigDecimal` y compara con `compareTo()`.
- `CommissionService.calculateCommission(BigDecimal amount)` valida `null` y montos negativos antes de consultar una sola vez al proveedor. Acepta cero, calcula la tasa sobre el monto total y devuelve el resultado con dos decimales usando `RoundingMode.HALF_UP`.

Los cálculos y límites monetarios usan `BigDecimal`; no se utiliza `double` ni `float`. `CommissionServiceTest` usa Mockito para simular solo el proveedor y probar el servicio real.

Para ejecutar el Ejercicio A y el análisis de mutaciones:

```bash
mvn "-Dtest=TieredCommissionRateProviderTest,CommissionServiceTest" test
mvn clean test
mvn pitest:mutationCoverage
```

Resultados de la fase A: 16 ejecuciones del ejercicio aprobadas y 17 pruebas en la suite de ese estado (incluida la prueba de contexto Spring). PIT 1.25.5 generó 11 mutantes y eliminó los 11 (100 %), con 0 supervivientes y 0 sin cobertura; las clases mutadas tuvieron 20/20 líneas cubiertas (100 %). En el estado actual A+B+C, PIT volvió a eliminar los 11 mutantes. El informe PIT copiado está en [evidencias/ejercicio-a/informe-pit/index.html](evidencias/ejercicio-a/informe-pit/index.html), con el detalle en [mutations.xml](evidencias/ejercicio-a/informe-pit/mutations.xml).

Consulta las [evidencias del Ejercicio A](evidencias/ejercicio-a/README.md), que enumeran las siete capturas existentes y explican qué demuestra cada una y sus límites.

## Ejercicio B implementado

`Transaction` mapea la tabla `transactions`, con `Long id` autogenerado, `LocalDateTime occurredAt` y `BigDecimal amount` con precisión 19 y escala 2. `TransactionRepository` extiende `JpaRepository<Transaction, Long>` y ofrece `findByOccurredAtBetweenOrderByOccurredAtAsc(start, end)`, inclusivo en ambos extremos y ordenado cronológicamente.

`TransactionRepositoryTestSupport` define los mismos ocho escenarios para ambas bases. `TransactionRepositoryH2Test` los ejecuta con `@DataJpaTest` y H2 en memoria; `TransactionRepositoryPostgresIT` los hereda para PostgreSQL mediante Testcontainers, con la imagen configurada `postgres:16-alpine`. La prueba usa la URL, el usuario y la contraseña entregados por el contenedor, y Failsafe la ejecuta durante `verify`.

En PowerShell, se pueden repetir estas validaciones:

```powershell
mvn -Dtest=TransactionRepositoryH2Test test
docker info
mvn "-Dit.test=TransactionRepositoryPostgresIT" verify
mvn clean verify
```

En la validación del estado A+B (antes de C), H2 y PostgreSQL aprobaron 8 pruebas cada uno; `mvn clean verify` aprobó 33 pruebas (25 Surefire y 8 Failsafe). Los reportes de esa ejecución no registran el parche exacto de PostgreSQL. El [README de evidencias B](evidencias/ejercicio-b/README.md) conserva los escenarios, resultados y capturas de esa fase.

## Ejercicio C implementado

`PaymentGatewayClient` usa Spring `RestClient` con la URL `payment.gateway.base-url`, configurable mediante `PAYMENT_GATEWAY_BASE_URL` (por defecto `http://localhost:8089`). Envía JSON a `/payments/authorize`, convierte HTTP 200 en `PaymentAuthorizationResponse` y transforma HTTP 422 en `PaymentDeclinedException`, conservando código y mensaje. Los demás errores HTTP mantienen el manejo predeterminado de `RestClient`. No hay reintentos ni llamadas a proveedores reales.

`PaymentGatewayClientPactTest` verifica con el cliente real dos interacciones de consumidor bajo Pact V3: aprobación y rechazo. El contrato se genera automáticamente en [evidencias/ejercicio-c/contratos/PaymentTestLab-PaymentGatewayProvider.json](evidencias/ejercicio-c/contratos/PaymentTestLab-PaymentGatewayProvider.json). `PaymentGatewayClientWireMockTest` ejecuta dos pruebas independientes con un puerto dinámico para revisar la petición, el Content-Type, el JSON y las respuestas. Pact conserva el contrato compartible; WireMock simula las respuestas locales de estas pruebas. No se ejecutó verificación de proveedor porque el proyecto no incluye uno.

Resultados comprobados en los XML actuales: las pruebas específicas de C aprobaron 3/3; Surefire registró 28 pruebas y Failsafe 8, para 36 en `mvn clean verify`, todas sin fallos, errores u omisiones. En una ejecución PIT anterior documentada, `mvn clean verify pitest:mutationCoverage` terminó en BUILD SUCCESS y PIT eliminó 11/11 mutantes en las clases del Ejercicio A. Las cinco imágenes C están guardadas y descritas en [evidencias del Ejercicio C](evidencias/ejercicio-c/README.md): la 11 muestra Pact Consumer con 1 prueba aprobada, la 12/13 muestran las interacciones del contrato, la 14 las dos pruebas WireMock y la 15 `mvn clean verify` con Failsafe aprobado. La captura 15 muestra el resumen Failsafe de 8 pruebas y `BUILD SUCCESS`, pero no el conteo Surefire; los XML acreditan el total de 36.

Para arrancar la aplicación Spring (todavía no hay una API REST propia):

```bash
mvn spring-boot:run
```

La ruta `/` responderá 404, porque todavía no se han agregado controladores. Eso es normal y no indica un error de ejecución.

## Validación integral A+B+C

```bash
# Unitarias + integración (H2, PostgreSQL en Docker) + contratos HTTP
mvn clean verify

# Reproducción completa de pruebas Y generación del informe PIT
mvn clean verify pitest:mutationCoverage
```

`mvn clean verify` y `mvn clean verify pitest:mutationCoverage` pasaron para el estado A+B+C. PostgreSQL requiere Docker en funcionamiento. El comando `mvn test` ejecuta las pruebas Surefire, pero no la integración `*IT` de PostgreSQL, que corre durante `verify`.

Al finalizar, el informe PIT se generará normalmente en `target/pit-reports/index.html` y las salidas de Surefire/Failsafe en `target/surefire-reports/` y `target/failsafe-reports/`.

## Decisiones de diseño

Consulta [docs/01-DISENO-TECNICO.md](docs/01-DISENO-TECNICO.md), [docs/02-PLAN-DE-PRUEBAS.md](docs/02-PLAN-DE-PRUEBAS.md) y [docs/03-EVIDENCIAS-Y-ENTREGA.md](docs/03-EVIDENCIAS-Y-ENTREGA.md).

## Declaración del uso de IA

Se utilizaron **ChatGPT** y **Codex en VS Code** como herramientas de apoyo:

- **ChatGPT:** análisis de la consigna y la rúbrica, planificación, discusión de decisiones técnicas, revisión de código y pruebas, diagnóstico de errores y preparación de documentación.
- **Codex:** inspección y modificación del repositorio, apoyo a la implementación de clases y pruebas, ejecución de comandos Maven y Git, y revisión de resultados y evidencias.

**Criterio propio del estudiante:** las propuestas se revisaron antes de incorporarlas. Se decidió mantener los tres ejercicios como módulos de un único proyecto Maven, ejecutar la misma batería de ocho escenarios de persistencia en H2 y PostgreSQL, evitar llamadas a pasarelas de pago reales y declarar expresamente que no existe un proveedor Pact para verificar. El estudiante ejecutó y revisó las pruebas, comprobó las capturas y corrigió las evidencias 11 y 15 cuando la auditoría detectó que no correspondían con su descripción. La aceptación de resultados y las decisiones finales de alcance se hicieron tras revisar el comportamiento y las evidencias, no por aceptar automáticamente una respuesta de IA.

Los resultados indicados corresponden a ejecuciones observadas. No se realizó una verificación real del proveedor del contrato Pact porque el proyecto no contiene un servicio proveedor.

## Registro de incidencias y soluciones

Las incidencias de entorno, comandos y evidencias encontradas durante el desarrollo están documentadas en [docs/04-INCIDENCIAS-Y-RESOLUCIONES.md](docs/04-INCIDENCIAS-Y-RESOLUCIONES.md).

## Fuentes oficiales de consulta

- Spring Boot: https://docs.spring.io/spring-boot/3.5/reference/
- Testcontainers con Spring Boot: https://docs.spring.io/spring-boot/3.5/reference/testing/testcontainers.html
- JUnit 5: https://junit.org/junit5/docs/current/user-guide/
- Mockito: https://site.mockito.org/
- PIT: https://pitest.org/quickstart/maven/
- PIT JUnit5: https://github.com/pitest/pitest-junit5-plugin
- Pact JVM: https://docs.pact.io/implementation_guides/jvm/consumer/junit5
- WireMock: https://wiremock.org/docs/download-and-installation/
