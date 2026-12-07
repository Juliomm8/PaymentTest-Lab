# PaymentTest Lab

<p align="center">
  <strong>Laboratorio de pruebas unitarias, integración y contratos</strong><br/>
  <sub>Diseño y Arquitectura de Software · UDLA</sub>
</p>

<p align="center">
  <a href="https://juliomm8.github.io/PaymentTest-Lab/"><strong>↗ Abrir portfolio y galería de evidencias</strong></a>
</p>

<p align="center">
  <a href="https://github.com/Juliomm8/PaymentTest-Lab/actions/workflows/ci.yml">
    <img src="https://github.com/Juliomm8/PaymentTest-Lab/actions/workflows/ci.yml/badge.svg?branch=main" alt="Estado del CI en main"/>
  </a>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.16-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 3.5.16"/>
  <img src="https://img.shields.io/badge/Maven-3.10.0-C71A36?logo=apachemaven&logoColor=white" alt="Maven 3.10.0"/>
  <img src="https://img.shields.io/badge/Mutation%20testing-PIT-5B4B8A" alt="PIT mutation testing"/>
</p>

PaymentTest Lab reúne tres ejercicios independientes en un único proyecto Maven. El objetivo es demostrar cómo probar reglas de negocio, persistencia con distintos motores de base de datos y comunicación HTTP mediante contratos y servicios simulados.

> **Alcance:** el proyecto prueba un cliente de autorización de pagos; no realiza transacciones reales ni incluye una implementación del proveedor. Pact verifica el contrato desde el consumidor y deja preparado el artefacto para una futura verificación del proveedor.

## Navegación

- [Resumen de los ejercicios](#ejercicios)
- [Portfolio y galería de evidencias](#portfolio-y-galería-de-evidencias)
- [Resultados de validación](#resultados-de-validación)
- [Integración continua con GitHub Actions](#integración-continua-con-github-actions)
- [Requisitos y ejecución local](#requisitos-y-ejecución-local)
- [Evidencias y documentación](#evidencias-y-documentación)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Limitaciones conocidas](#limitaciones-conocidas)
- [Uso de herramientas de IA](#uso-de-herramientas-de-ia)

## Relación con la rúbrica

| Criterio | Puntos | Evidencia principal |
|---|---:|---|
| A · Pruebas unitarias | 3,5 | Casos límite, redondeo, estructura AAA, nombres claros e informe PIT. PIT eliminó 11/11 mutantes; no quedaron mutantes supervivientes. |
| B · Integración | 3,0 | `@DataJpaTest`, consulta por rango de fechas y los mismos ocho escenarios en PostgreSQL con Testcontainers. |
| C · Contratos | 2,5 | Contrato Pact con aprobación y rechazo, más dos pruebas independientes con WireMock. |
| Entrega | 1,0 | Código Maven reproducible, instrucciones, CI y capturas de pruebas aprobadas. |

## Ejercicios

| Ejercicio | Qué se implementó | Cómo se comprueba |
|---|---|---|
| **A · Unitarias y mutation testing** | Cálculo de comisiones por tramos, validación de montos y redondeo con `BigDecimal`. Mockito aísla el proveedor de tasas. | JUnit 5, pruebas de límites y redondeo, Mockito y PIT. |
| **B · Integración con base de datos** | Consulta de transacciones por intervalo de fechas, inclusiva en ambos extremos y ordenada cronológicamente. | La misma batería de 8 escenarios con `@DataJpaTest` en H2 y PostgreSQL mediante Testcontainers. |
| **C · Contratos HTTP** | Cliente `RestClient` para `POST /payments/authorize`, con respuesta aprobada y rechazo de negocio. | Una prueba Pact Consumer con dos interacciones y dos pruebas independientes con WireMock. |

## Resultados de validación

La última ejecución local reportada sobre `main` utilizó JDK 17.0.20.1, Maven 3.10.0 y Docker operativo. El comando ejecutado fue:

```bash
mvn clean verify pitest:mutationCoverage
```

| Verificación | Resultado reportado |
|---|---:|
| Surefire · pruebas unitarias y de contexto | **28 aprobadas** |
| Failsafe · integración PostgreSQL | **8 aprobadas** |
| Total | **36 aprobadas** |
| Fallos / errores / omitidas | **0 / 0 / 0** |
| Mutantes PIT | **11 eliminados de 11** |
| Mutantes supervivientes / sin cobertura | **0 / 0** |
| Cobertura de mutación | **100 %** |
| Líneas cubiertas por PIT | **20 de 20 (100 %)** |

La ejecución local documentada corresponde al commit `cffde2d` y se realizó con JDK 17.0.20.1, Maven 3.10.0 y Docker operativo. Después de integrar los Pull Requests #5 y #6, GitHub Actions completó con éxito la [ejecución 20 del CI](https://github.com/Juliomm8/PaymentTest-Lab/actions/runs/47929261109) sobre `main`, commit `34e5c31`: 28 pruebas Surefire, 8 pruebas Failsafe en PostgreSQL, 36 en total, 0 fallos, 0 errores, 0 omitidas, 11/11 mutantes PIT eliminados y 20/20 líneas cubiertas en las clases configuradas del Ejercicio A. El [workflow de GitHub Pages, ejecución 12](https://github.com/Juliomm8/PaymentTest-Lab/actions/runs/47929261125), también terminó correctamente para ese commit. La ejecución local y las ejecuciones remotas se presentan como validaciones separadas.

## Integración continua con GitHub Actions

El workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) automatiza la misma validación principal del proyecto.

**Cuándo se ejecuta**

- Al abrir o actualizar un Pull Request dirigido a `main`.
- En cada push a `main`.
- Manualmente desde la pestaña **Actions** mediante `workflow_dispatch`.

**Qué hace**

1. Descarga el repositorio.
2. Configura Eclipse Temurin JDK 17 y la caché de dependencias Maven.
3. Ejecuta `mvn clean verify pitest:mutationCoverage`.
4. Ejecuta las pruebas de integración PostgreSQL con Testcontainers usando Docker del runner.
5. Publica los reportes Surefire, Failsafe, PIT y el contrato Pact como artefacto de la ejecución, con retención de 14 días.
6. Usa acciones oficiales fijadas a SHA de commit para evitar que una etiqueta mutable cambie el código ejecutado. Dependabot revisa semanalmente sus actualizaciones.

```mermaid
flowchart TD
    A["Pull Request hacia main o push a main"] --> B["GitHub Actions · Ubuntu"]
    B --> C["Configurar JDK 17 y Maven"]
    C --> D["mvn clean verify"]
    D --> E["Surefire · unitarias, H2 y contratos"]
    D --> F["Failsafe · PostgreSQL con Testcontainers"]
    E --> G["PIT · mutationCoverage"]
    F --> G
    G --> H["Publicar reportes y contrato Pact"]
```

Los reportes descargables se encuentran en **Actions → ejecución del workflow → Artifacts**. El CI comprueba compilación, pruebas automatizadas y mutation testing; no sustituye la verificación de un proveedor Pact real ni una prueba manual de una pasarela de pagos.

### Actualizaciones y revisión de cambios

[`.github/dependabot.yml`](.github/dependabot.yml) programa revisiones semanales de dependencias Maven y acciones de GitHub. Cuando detecta actualizaciones, Dependabot propone Pull Requests para que puedan revisarse y validarse con el CI antes de integrarlas. El archivo [`.github/pull_request_template.md`](.github/pull_request_template.md) recuerda qué debe describirse y comprobarse antes de solicitar una revisión.

## Portfolio y galería de evidencias

La [presentación publicada en GitHub Pages](https://juliomm8.github.io/PaymentTest-Lab/) reúne los tres ejercicios, los resultados, la documentación y las quince capturas originales. Incluye búsqueda, filtros por ejercicio y un visor para ampliar las imágenes. El sitio es estático y está separado de la aplicación Spring Boot: no agrega una interfaz ni dependencias al proyecto Java.

El workflow [`.github/workflows/pages.yml`](.github/workflows/pages.yml) prepara el contenido de `site/` junto con `docs/`, `evidencias/`, el README y el POM. Se ejecuta al publicar cambios en `main` y en la rama de presentación, y también puede iniciarse manualmente. El CI de Maven y el despliegue de Pages son procesos independientes.

## Requisitos y ejecución local

### Requisitos

| Herramienta | Versión / uso |
|---|---|
| JDK | Java 17 |
| Maven | 3.9.15 en el runner de GitHub Actions; 3.10.0 en la validación local documentada |
| Docker | Necesario para PostgreSQL/Testcontainers del Ejercicio B |
| IDE | VS Code o IntelliJ IDEA, opcional |

Comprueba que Java y Maven usan el JDK esperado y que Docker está activo:

```bash
java -version
javac -version
mvn --version
docker info
```

### Ejecutar todas las pruebas y PIT

Desde la carpeta que contiene `pom.xml`:

```bash
mvn clean verify pitest:mutationCoverage
```

- `clean` elimina resultados de compilaciones anteriores.
- `verify` ejecuta Surefire y Failsafe, incluidas las pruebas PostgreSQL con Testcontainers.
- `pitest:mutationCoverage` ejecuta mutation testing sobre las clases del Ejercicio A.

En PowerShell, para ejecutar únicamente la integración PostgreSQL:

```powershell
mvn "-Dit.test=TransactionRepositoryPostgresIT" verify
```

**Importante:** `mvn test` ejecuta las pruebas Surefire, pero no las pruebas `*IT` de Failsafe. Para comprobar también PostgreSQL se debe utilizar `verify`.

### Dónde quedan los reportes

| Reporte | Ruta |
|---|---|
| Pruebas unitarias | `target/surefire-reports/` |
| Pruebas de integración | `target/failsafe-reports/` |
| Informe PIT | `target/pit-reports/index.html` |
| XML de mutation testing | `target/pit-reports/mutations.xml` |
| Contrato Pact generado | `evidencias/ejercicio-c/contratos/PaymentTestLab-PaymentGatewayProvider.json` |

Los directorios `target/` están excluidos de Git. En GitHub Actions, los reportes de cada ejecución se pueden descargar desde sus artefactos.

## Detalle de los ejercicios

<details>
<summary><strong>Ejercicio A · Pruebas unitarias y PIT</strong></summary>

El paquete `com.paymenttestlab.commissions` separa el contrato `CommissionRateProvider`, su implementación `TieredCommissionRateProvider` y el servicio `CommissionService`.

| Tramo del monto | Tasa |
|---|---:|
| De 0.00 a 100.00 | 2 % |
| Mayor a 100.00 y hasta 500.00 | 1,5 % |
| Mayor a 500.00 | 1 % |

El servicio rechaza montos nulos y negativos, acepta cero y redondea a dos decimales con `RoundingMode.HALF_UP`. Los cálculos utilizan `BigDecimal`.

Las pruebas siguen la estructura preparar–ejecutar–verificar (Arrange–Act–Assert) y usan nombres que describen el comportamiento. Verifican los límites de cada tramo, valores inmediatamente anteriores y posteriores, redondeo, monto cero, entradas inválidas e interacciones con el proveedor simulado. PIT generó 11 mutantes y las pruebas eliminaron los 11: no quedaron mutantes vivos o supervivientes; el XML permite revisar el estado y la prueba que eliminó cada uno.

**Evidencias:** [README de evidencias A](evidencias/ejercicio-a/README.md) · [Informe PIT HTML](evidencias/ejercicio-a/informe-pit/index.html) · [Mutaciones XML](evidencias/ejercicio-a/informe-pit/mutations.xml)

</details>

<details>
<summary><strong>Ejercicio B · Integración H2 y PostgreSQL</strong></summary>

`TransactionRepository` consulta transacciones mediante `findByOccurredAtBetweenOrderByOccurredAtAsc(start, end)`. El intervalo incluye ambas fechas y los resultados se ordenan cronológicamente.

La clase `TransactionRepositoryTestSupport` contiene ocho escenarios compartidos. `TransactionRepositoryH2Test` los ejecuta con H2 en memoria; `TransactionRepositoryPostgresIT` reutiliza los mismos escenarios en un contenedor `postgres:16-alpine`.

La comparación entre motores permite comprobar el comportamiento con una base embebida y, además, con PostgreSQL real. No se afirma que ambos motores sean idénticos.

**Evidencias:** [README de evidencias B](evidencias/ejercicio-b/README.md) · [Diseño técnico](docs/01-DISENO-TECNICO.md) · [Plan de pruebas](docs/02-PLAN-DE-PRUEBAS.md)

</details>

<details>
<summary><strong>Ejercicio C · Pact Consumer y WireMock</strong></summary>

`PaymentGatewayClient` utiliza Spring `RestClient` y envía solicitudes JSON a `/payments/authorize`. La URL base se configura con `PAYMENT_GATEWAY_BASE_URL`; el valor local predeterminado es `http://localhost:8089`.

| Escenario | Respuesta simulada | Resultado esperado |
|---|---|---|
| Aprobación | HTTP 200 · `AUTH-001` · `APPROVED` | Devuelve `PaymentAuthorizationResponse`. |
| Rechazo | HTTP 422 · `PAYMENT_DECLINED` | Lanza `PaymentDeclinedException` conservando código y mensaje. |

Pact Consumer genera un contrato compartible con las dos interacciones. WireMock ejecuta dos pruebas HTTP independientes, verificando método, ruta, Content-Type, cuerpo y respuesta.

**Límite declarado:** no existe un proveedor real dentro del repositorio. Por tanto, se probó el consumidor contra el MockServer de Pact y contra WireMock, pero no se ejecutó una verificación Pact del lado proveedor.

**Evidencias:** [README de evidencias C](evidencias/ejercicio-c/README.md) · [Contrato Pact JSON](evidencias/ejercicio-c/contratos/PaymentTestLab-PaymentGatewayProvider.json)

</details>

## Evidencias visuales

Las capturas completas y su explicación están organizadas por ejercicio. Estas imágenes permiten ubicar rápidamente los resultados principales:

<p align="center">
  <a href="evidencias/ejercicio-a/03-pit-resumen.png">
    <img src="evidencias/ejercicio-a/03-pit-resumen.png" width="31%" alt="Resumen del informe PIT"/>
  </a>
  <a href="evidencias/ejercicio-b/09-pruebas-postgresql.png">
    <img src="evidencias/ejercicio-b/09-pruebas-postgresql.png" width="31%" alt="Pruebas de integración PostgreSQL"/>
  </a>
  <a href="evidencias/ejercicio-c/11-pact-consumer.png">
    <img src="evidencias/ejercicio-c/11-pact-consumer.png" width="31%" alt="Prueba Pact Consumer"/>
  </a>
</p>

| Carpeta | Contenido |
|---|---|
| [Ejercicio A](evidencias/ejercicio-a/) | Siete capturas, explicación y reporte PIT HTML/XML. |
| [Ejercicio B](evidencias/ejercicio-b/) | Tres capturas y detalle de los ocho escenarios en H2 y PostgreSQL. |
| [Ejercicio C](evidencias/ejercicio-c/) | Cinco capturas, explicación y contrato Pact JSON. |

## Documentación

- [Diseño técnico](docs/01-DISENO-TECNICO.md)
- [Plan de pruebas y resultados](docs/02-PLAN-DE-PRUEBAS.md)
- [Evidencias y entrega](docs/03-EVIDENCIAS-Y-ENTREGA.md)
- [Registro de incidencias y resoluciones](docs/04-INCIDENCIAS-Y-RESOLUCIONES.md)

## Estructura del proyecto

```text
PaymentTest-Lab/
├── .github/
│   ├── dependabot.yml
│   ├── pull_request_template.md
│   └── workflows/
│       ├── ci.yml
│       └── pages.yml
├── docs/
│   ├── 01-DISENO-TECNICO.md
│   ├── 02-PLAN-DE-PRUEBAS.md
│   ├── 03-EVIDENCIAS-Y-ENTREGA.md
│   └── 04-INCIDENCIAS-Y-RESOLUCIONES.md
├── site/                  # Portfolio estático de evaluación
├── evidencias/
│   ├── ejercicio-a/
│   ├── ejercicio-b/
│   └── ejercicio-c/
├── src/
│   ├── main/java/com/paymenttestlab/
│   │   ├── commissions/
│   │   ├── transactions/
│   │   └── payments/
│   └── test/java/com/paymenttestlab/
│       ├── commissions/
│       ├── transactions/
│       └── payments/
└── pom.xml
```

## Limitaciones conocidas

- El proyecto no contiene una pasarela de pagos ni un proveedor HTTP real.
- El contrato Pact está generado desde el consumidor; falta ejecutar la verificación del lado proveedor cuando exista ese servicio.
- La aplicación no expone controladores REST propios. Un `404` en la ruta raíz al arrancar Spring Boot es esperado y no representa una prueba fallida.
- PostgreSQL en las pruebas depende de Docker y Testcontainers.
- Los reportes Maven dentro de `target/` son generados localmente o por CI y no se versionan como resultados de cada ejecución.

## Uso de herramientas de IA

Se utilizaron **ChatGPT** y **Codex en VS Code** como herramientas de apoyo para analizar la consigna y la rúbrica, planificar, revisar código y pruebas, diagnosticar errores, modificar archivos y preparar documentación.

El estudiante revisó las propuestas, ejecutó y comprobó las pruebas, corrigió evidencias y tomó las decisiones finales: mantener los tres ejercicios en un proyecto Maven, ejecutar los mismos escenarios de persistencia en H2 y PostgreSQL, no realizar pagos reales y declarar que no existe un proveedor Pact para verificar. Las herramientas de IA no sustituyeron la revisión de los resultados ni la aceptación de las decisiones técnicas.

## Fuentes oficiales

- [Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/reference/)
- [Spring Boot · Testcontainers](https://docs.spring.io/spring-boot/3.5/reference/testing/testcontainers.html)
- [JUnit 5](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito](https://site.mockito.org/)
- [PIT · Maven Quickstart](https://pitest.org/quickstart/maven/)
- [PIT JUnit 5 Plugin](https://github.com/pitest/pitest-junit5-plugin)
- [Pact JVM · Consumer JUnit 5](https://docs.pact.io/implementation_guides/jvm/consumer/junit5)
- [WireMock](https://wiremock.org/docs/)
