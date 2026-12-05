# PaymentTest Lab — Estrategia de Pruebas (UDLA)

> **Estado actual: fase 1 — diseño técnico y estructura inicial.**
> Las funcionalidades de los ejercicios A, B y C **aún no están implementadas**.
> En esta fase se entrega una base preparada para desarrollarlas y verificarlas.

## Objetivo

Reunir en un único proyecto Java tres ejercicios independientes:

- **A / Comisiones:** `CommissionService` con tramos, bordes, redondeo y montos inválidos. JUnit 5, Mockito y PIT.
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
│   │   │   ├── transactions/
│   │   │   └── payments/
│   │   └── resources/application.yml
│   └── test/java/com/paymenttestlab/
│       ├── PaymentTestLabApplicationTest.java
│       ├── commissions/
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
2. **Apache Maven 3.10.0** (versión validada en fase 1; comprueba con `mvn -version`).
3. **Docker Desktop**, con motor activo, para las pruebas de PostgreSQL/Testcontainers que se agregaran en la fase 3 (`docker info`).
4. **VS Code** con Extension Pack for Java, o IntelliJ IDEA (opcional, para editar).
5. Conexion a internet en la primera ejecución para descargar dependencias Maven.

> Docker NO es necesario para la primera prueba de arranque de Spring en la fase 1 ni para el ejercicio A.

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

En la validación de fase 1, `mvn clean test` ejecutó solamente `PaymentTestLabApplicationTest`: 1 prueba aprobada, sin fallos ni errores. Este resultado valida el arranque del contexto Spring; no sustituye las pruebas funcionales A/B/C ni constituye una captura de evidencia.

Para arrancar la base de Spring (NO hay API propia en fase 1):

```bash
mvn spring-boot:run
```

La ruta `/` responderá 404, porque todavía no se han agregado controladores. Eso es normal y no indica un error de ejecución.

## Comandos que usaremos cuando los tres ejercicios estén terminados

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

## Declaración del uso de IA (estado inicial)

Se utilizó ChatGPT para analizar la consigna y rúbrica, proponer la organización de un proyecto único y preparar esta estructura y borrador de configuración. La selección final de reglas de negocio, los cambios introducidos por el estudiante y las pruebas realmente ejecutadas se documentarán en el README final. **No se declaran pruebas aprobadas sin haberlas ejecutado y observado.**

## Fuentes oficiales de consulta

- Spring Boot: https://docs.spring.io/spring-boot/3.5/reference/
- Testcontainers con Spring Boot: https://docs.spring.io/spring-boot/3.5/reference/testing/testcontainers.html
- JUnit 5: https://junit.org/junit5/docs/current/user-guide/
- Mockito: https://site.mockito.org/
- PIT: https://pitest.org/quickstart/maven/
- PIT JUnit5: https://github.com/pitest/pitest-junit5-plugin
- Pact JVM: https://docs.pact.io/implementation_guides/jvm/consumer/junit5
- WireMock: https://wiremock.org/docs/download-and-installation/
