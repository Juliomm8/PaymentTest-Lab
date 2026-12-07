# PaymentTest Lab — Estrategia de Pruebas (UDLA)

> **Estado actual: fase 2 — Ejercicio A implementado y verificado.**
> Los ejercicios B y C **aún no están implementados**.
> La base mantiene los tres ejercicios separados para desarrollarlos y verificarlos por etapas.

## Objetivo

Reunir en un único proyecto Java tres ejercicios independientes:

- **A / Comisiones:** implementado con tasas por tramos, validación monetaria, redondeo y pruebas JUnit 5/Mockito/PIT.
- **B / Transacciones:** `TransactionRepository`, consultas de fechas con `@DataJpaTest` en H2 y la misma batería en PostgreSQL con Testcontainers.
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
│   │   │   └── payments/
│   │   └── resources/application.yml
│   └── test/java/com/paymenttestlab/
│       ├── PaymentTestLabApplicationTest.java
│       ├── commissions/
│       │   ├── TieredCommissionRateProviderTest.java
│       │   └── CommissionServiceTest.java
│       ├── transactions/
│       └── payments/
├── docs/
│   ├── 01-DISENO-TECNICO.md
│   ├── 02-PLAN-DE-PRUEBAS.md
│   └── 03-EVIDENCIAS-Y-ENTREGA.md
└── evidencias/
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
mvn clean test
```

En la validación registrada, `mvn clean test` ejecutó 17 pruebas: 0 fallos, 0 errores y 0 omitidas. Incluye 16 ejecuciones del Ejercicio A y 1 prueba de arranque del contexto Spring.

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

Para arrancar la aplicación Spring (todavía no hay una API REST propia):

```bash
mvn spring-boot:run
```

La ruta `/` responderá 404, porque todavía no se han agregado controladores. Eso es normal y no indica un error de ejecución.

## Verificación integral cuando B y C estén terminados

```bash
# Unitarias + integración (H2, PostgreSQL en Docker) + contratos HTTP
mvn clean verify

# Reproducción completa de pruebas Y generación del informe PIT
mvn clean verify pitest:mutationCoverage
```

Estos comandos son una **meta de integración**, no una declaración de que todas las pruebas ya funcionan. Para ejecutar el conjunto completo será necesario tener Docker en funcionamiento.

Al finalizar, el informe PIT se generará normalmente en `target/pit-reports/index.html` y las salidas de Surefire/Failsafe en `target/surefire-reports/` y `target/failsafe-reports/`.

## Decisiones de diseño

Consulta [docs/01-DISENO-TECNICO.md](docs/01-DISENO-TECNICO.md), [docs/02-PLAN-DE-PRUEBAS.md](docs/02-PLAN-DE-PRUEBAS.md) y [docs/03-EVIDENCIAS-Y-ENTREGA.md](docs/03-EVIDENCIAS-Y-ENTREGA.md).

## Declaración del uso de IA

Se utilizó ChatGPT para analizar la consigna y rúbrica, preparar la estructura y apoyar la implementación y las pruebas del Ejercicio A. Las reglas implementadas son las documentadas para la actividad. Los resultados indicados corresponden a ejecuciones observadas; los ejercicios B y C y sus resultados siguen pendientes.

## Fuentes oficiales de consulta

- Spring Boot: https://docs.spring.io/spring-boot/3.5/reference/
- Testcontainers con Spring Boot: https://docs.spring.io/spring-boot/3.5/reference/testing/testcontainers.html
- JUnit 5: https://junit.org/junit5/docs/current/user-guide/
- Mockito: https://site.mockito.org/
- PIT: https://pitest.org/quickstart/maven/
- PIT JUnit5: https://github.com/pitest/pitest-junit5-plugin
- Pact JVM: https://docs.pact.io/implementation_guides/jvm/consumer/junit5
- WireMock: https://wiremock.org/docs/download-and-installation/
