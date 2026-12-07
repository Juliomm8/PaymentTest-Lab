# PaymentTest Lab — Estrategia de Pruebas (UDLA)

> **Estado actual: fase 3 — Ejercicios A y B implementados y verificados.**
> El ejercicio C **aún no está implementado**.
> La base mantiene los tres ejercicios separados para desarrollarlos y verificarlos por etapas.

## Objetivo

Reunir en un único proyecto Java tres ejercicios independientes:

- **A / Comisiones:** implementado con tasas por tramos, validación monetaria, redondeo y pruebas JUnit 5/Mockito/PIT.
- **B / Transacciones:** implementado con `TransactionRepository`; la misma batería `@DataJpaTest` pasa en H2 y PostgreSQL real mediante Testcontainers.
- **C / Contratos:** consumidor HTTP de `POST /payments/authorize`, contrato Pact (éxito + error), dos simulaciones WireMock y explicación de cómo verificaría el proveedor.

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
│   └── 03-EVIDENCIAS-Y-ENTREGA.md
└── evidencias/
    ├── ejercicio-a/
    └── ejercicio-b/
```

## Requisitos previos

1. **JDK 17** (comprueba con `java -version`).
2. **Apache Maven 3.10.0** (comprueba con `mvn -version`).
3. **Docker Desktop**, con motor activo, para las pruebas de PostgreSQL/Testcontainers del Ejercicio B (`docker info`).
4. **VS Code** con Extension Pack for Java, o IntelliJ IDEA (opcional, para editar).
5. Conexion a internet en la primera ejecución para descargar dependencias Maven.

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

La validación integral actual aprobó 33 pruebas: 25 con Surefire (16 del Ejercicio A, 8 de H2 y 1 de arranque Spring) y 8 con Failsafe en PostgreSQL, sin fallos, errores ni omisiones.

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

Resultados registrados: 16 ejecuciones del Ejercicio A aprobadas; la suite completa tuvo 17 pruebas aprobadas. PIT 1.25.5 generó 11 mutantes y eliminó los 11 (100 %), con 0 supervivientes y 0 sin cobertura; las clases mutadas tuvieron 20/20 líneas cubiertas (100 %). El informe PIT incluido en el repositorio está en [evidencias/ejercicio-a/informe-pit/index.html](evidencias/ejercicio-a/informe-pit/index.html), con el detalle en [mutations.xml](evidencias/ejercicio-a/informe-pit/mutations.xml).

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

Según los reportes XML disponibles: H2, 8 pruebas aprobadas; PostgreSQL, 8 pruebas aprobadas; `mvn clean verify`, 33 pruebas aprobadas (25 Surefire y 8 Failsafe), sin fallos, errores ni omisiones. Los reportes no registran el parche exacto de PostgreSQL. El [README de evidencias B](evidencias/ejercicio-b/README.md) documenta los escenarios, comandos, resultados y las tres capturas existentes, con el alcance de cada una.

Para arrancar la aplicación Spring (todavía no hay una API REST propia):

```bash
mvn spring-boot:run
```

La ruta `/` responderá 404, porque todavía no se han agregado controladores. Eso es normal y no indica un error de ejecución.

## Verificación integral final cuando C esté implementado

```bash
# Unitarias + integración (H2, PostgreSQL en Docker) + contratos HTTP
mvn clean verify

# Reproducción completa de pruebas Y generación del informe PIT
mvn clean verify pitest:mutationCoverage
```

`mvn clean verify` ya pasó para el estado actual A+B. Repetir la validación integral y PIT cuando se implemente C; PostgreSQL requiere Docker en funcionamiento.

Al finalizar, el informe PIT se generará normalmente en `target/pit-reports/index.html` y las salidas de Surefire/Failsafe en `target/surefire-reports/` y `target/failsafe-reports/`.

## Decisiones de diseño

Consulta [docs/01-DISENO-TECNICO.md](docs/01-DISENO-TECNICO.md), [docs/02-PLAN-DE-PRUEBAS.md](docs/02-PLAN-DE-PRUEBAS.md) y [docs/03-EVIDENCIAS-Y-ENTREGA.md](docs/03-EVIDENCIAS-Y-ENTREGA.md).

## Declaración del uso de IA

Se utilizó ChatGPT para analizar la consigna y rúbrica, preparar la estructura y apoyar el diseño, la implementación, las pruebas y la documentación de los ejercicios A y B. Los resultados indicados corresponden a ejecuciones observadas; el ejercicio C y sus resultados siguen pendientes.

## Fuentes oficiales de consulta

- Spring Boot: https://docs.spring.io/spring-boot/3.5/reference/
- Testcontainers con Spring Boot: https://docs.spring.io/spring-boot/3.5/reference/testing/testcontainers.html
- JUnit 5: https://junit.org/junit5/docs/current/user-guide/
- Mockito: https://site.mockito.org/
- PIT: https://pitest.org/quickstart/maven/
- PIT JUnit5: https://github.com/pitest/pitest-junit5-plugin
- Pact JVM: https://docs.pact.io/implementation_guides/jvm/consumer/junit5
- WireMock: https://wiremock.org/docs/download-and-installation/
