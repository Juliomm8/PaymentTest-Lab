# PaymentTest Lab

<p align="center">
  <strong>Laboratorio de estrategia de pruebas de software</strong><br>
  <sub>Diseño y Arquitectura de Software · UDLA</sub>
</p>

<p align="center">
  <a href="https://juliomm8.github.io/PaymentTest-Lab/"><strong>↗ Abrir portfolio y galería de evidencias</strong></a>
</p>

<p align="center">
  <a href="https://github.com/Juliomm8/PaymentTest-Lab/actions/workflows/ci.yml"><img src="https://github.com/Juliomm8/PaymentTest-Lab/actions/workflows/ci.yml/badge.svg?branch=main" alt="Estado del CI en main"></a>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.16-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 3.5.16">
  <img src="https://img.shields.io/badge/Maven-3.10.0-C71A36?logo=apachemaven&logoColor=white" alt="Maven 3.10.0">
  <img src="https://img.shields.io/badge/PIT-11%2F11%20mutantes-5B4B8A" alt="PIT: 11 de 11 mutantes eliminados en Ejercicio A">
</p>

PaymentTest Lab reúne tres ejercicios independientes en un proyecto Java 17 y Maven. El laboratorio muestra cómo probar reglas de negocio, persistencia en motores distintos y comunicación HTTP mediante contratos y servicios simulados. La [página de presentación](https://juliomm8.github.io/PaymentTest-Lab/) ofrece un recorrido responsive, búsqueda y filtros para explorar las quince capturas originales, ampliarlas y abrir sus archivos sin recortarlas.

> **Alcance:** se prueba un cliente de autorización de pagos. No hay pasarela de pagos ni proveedor HTTP real; Pact verifica las expectativas desde el consumidor y deja un contrato para una futura verificación del lado proveedor.

## Resultados de validación

La ejecución local integral se realizó en esta rama con JDK 17 y Docker operativo mediante <code>mvn clean verify pitest:mutationCoverage</code>. Los reportes generados registraron:

| Indicador | Resultado | Alcance |
|---|---:|---|
| Surefire | **28 aprobadas** | Unitarias, contexto Spring, H2 y Pact/WireMock |
| Failsafe | **8 aprobadas** | PostgreSQL con Testcontainers |
| Total | **36 aprobadas** | 0 fallos, 0 errores y 0 omitidas |
| Mutantes PIT | **11/11 eliminados** | CommissionService y TieredCommissionRateProvider |
| Supervivientes / sin cobertura | **0 / 0** | Clases configuradas para PIT |
| Líneas cubiertas por PIT | **20/20 (100 %)** | Solo las clases mutadas del Ejercicio A |

PIT no representa cobertura global del laboratorio. Los XML de Surefire/Failsafe y el detalle de mutaciones se generan bajo <code>target/</code>; el informe PIT versionado se consulta en [evidencias/ejercicio-a/informe-pit/index.html](evidencias/ejercicio-a/informe-pit/index.html).

El workflow CI de <code>main</code> tiene una ejecución remota completada con éxito en el commit <code>c0ff405</code> el 7 de diciembre de 2026 (UTC): [ver ejecución 47753627542](https://github.com/Juliomm8/PaymentTest-Lab/actions/runs/47753627542). El badge consulta el estado actual del workflow; la ejecución local y la de GitHub Actions son resultados separados.

## Ejercicios

| Ejercicio | Implementación | Estrategia de prueba |
|---|---|---|
| **A · Pruebas unitarias** | Comisión por tramos, validaciones y redondeo monetario con <code>BigDecimal</code> y <code>RoundingMode.HALF_UP</code>. | JUnit 5, Mockito para aislar solo el proveedor y PIT para mutation testing. |
| **B · Pruebas de integración** | Consulta inclusiva y ordenada de transacciones mediante Spring Data JPA. | La misma batería de ocho casos con <code>@DataJpaTest</code> en H2 y PostgreSQL real mediante Testcontainers. |
| **C · Pruebas de contratos** | Cliente <code>RestClient</code> configurable para <code>POST /payments/authorize</code>; interpreta aprobación HTTP 200 y rechazo HTTP 422. | Una prueba Pact Consumer con dos interacciones y dos pruebas WireMock independientes. No hay verificación de proveedor real. |

### Resumen técnico

- **A:** <code>CommissionRateProvider</code> define el contrato; <code>TieredCommissionRateProvider</code> selecciona la tasa; <code>CommissionService</code> valida, calcula y redondea. El cálculo usa importes, tasas y límites <code>BigDecimal</code>.
- **B:** <code>TransactionRepository</code> consulta el intervalo por fecha; <code>TransactionRepositoryTestSupport</code> comparte los ocho escenarios entre H2 y PostgreSQL. La captura 08 muestra el comando y el resumen H2, pero deja abierta una pestaña del editor de A; su límite de contexto está explicado en el [README de evidencias B](evidencias/ejercicio-b/README.md).
- **C:** Pact genera el contrato del consumidor y WireMock simula respuestas HTTP. El JSON contiene aprobación <code>TX-001</code> y rechazo <code>TX-002</code>; no se contacta ningún proveedor real.

## Integración continua

[<code>.github/workflows/ci.yml</code>](.github/workflows/ci.yml) ejecuta <code>mvn --batch-mode --no-transfer-progress clean verify pitest:mutationCoverage</code> al abrir o actualizar un Pull Request dirigido a <code>main</code>, al hacer push a <code>main</code> o manualmente. Configura Temurin JDK 17, corre las pruebas de Surefire y Failsafe —incluido PostgreSQL en Docker— y genera PIT. Al finalizar, publica los XML, el informe PIT y el contrato Pact como artefactos de la ejecución con retención de 14 días.

<pre>Push a main o Pull Request
        ↓
GitHub Actions · JDK 17
        ↓
Maven clean verify
   ↙             ↘
Surefire       Failsafe / PostgreSQL
   ↘             ↙
PIT · clases de comisiones
        ↓
Reportes y contrato Pact</pre>

El [workflow de GitHub Pages](.github/workflows/pages.yml) está separado del CI. Publica el sitio estático desde <code>feature/github-pages-showcase</code> para revisión y desde <code>main</code> después de integrarlo. El portfolio incluye navegación adaptable, búsqueda y filtros, visor accesible para las capturas, accesos al informe PIT y al contrato Pact, y comandos reproducibles. La aplicación Spring Boot no incluye una interfaz de usuario; el sitio de <code>site/</code> es una presentación académica separada y no agrega funcionalidad al producto Java.

## Requisitos y ejecución

| Herramienta | Uso |
|---|---|
| JDK 17 | Compilar y ejecutar la aplicación y las pruebas |
| Maven | Compilar, probar y generar informes |
| Docker | Necesario para PostgreSQL/Testcontainers del Ejercicio B |
| IDE | VS Code o IntelliJ IDEA, opcional |

En PowerShell, desde la carpeta que contiene <code>pom.xml</code>:

    java -version
    javac -version
    mvn --version
    docker info
    mvn clean verify pitest:mutationCoverage

<code>mvn test</code> ejecuta Surefire, pero no la clase <code>*IT</code> de Failsafe. Se necesita <code>verify</code> para incluir la integración PostgreSQL.

| Resultado | Ruta |
|---|---|
| Pruebas unitarias | <code>target/surefire-reports/</code> |
| Integración PostgreSQL | <code>target/failsafe-reports/</code> |
| Informe PIT HTML | <code>target/pit-reports/index.html</code> |
| Mutaciones PIT XML | <code>target/pit-reports/mutations.xml</code> |
| Copia legible del informe PIT | [evidencias/ejercicio-a/informe-pit/](evidencias/ejercicio-a/informe-pit/index.html) |
| Contrato Pact generado | [PaymentTestLab-PaymentGatewayProvider.json](evidencias/ejercicio-c/contratos/PaymentTestLab-PaymentGatewayProvider.json) |

Los reportes bajo <code>target/</code> son generados y están excluidos de Git. En Actions se descargan desde el artefacto de la ejecución. El informe PIT HTML completo se conserva en el repositorio.

## Evidencias y documentación

La [galería de GitHub Pages](https://juliomm8.github.io/PaymentTest-Lab/#evidencias) agrupa las capturas 01 a 15. Se puede filtrar por ejercicio, buscar por número, título o descripción, abrir cada imagen completa con navegación de teclado y abrir el archivo original; los PNG se conservan sin cambios. Cada README de evidencias explica lo que la captura demuestra y sus límites:

- [Ejercicio A](evidencias/ejercicio-a/README.md): siete capturas y reporte PIT HTML/XML.
- [Ejercicio B](evidencias/ejercicio-b/README.md): tres capturas y ocho escenarios por motor. La captura 08 muestra una terminal H2, pero el editor abierto conserva una captura de A; los XML son la referencia para los resultados por motor.
- [Ejercicio C](evidencias/ejercicio-c/README.md): cinco capturas y contrato Pact JSON.

Documentación técnica: [diseño técnico](docs/01-DISENO-TECNICO.md) · [plan de pruebas](docs/02-PLAN-DE-PRUEBAS.md) · [evidencias y entrega](docs/03-EVIDENCIAS-Y-ENTREGA.md) · [incidencias y resoluciones](docs/04-INCIDENCIAS-Y-RESOLUCIONES.md).

## Estructura

    PaymentTest-Lab/
    ├── .github/workflows/
    │   ├── ci.yml
    │   └── pages.yml
    ├── docs/
    ├── evidencias/
    │   ├── ejercicio-a/       # Capturas e informe PIT
    │   ├── ejercicio-b/       # Capturas H2 y PostgreSQL
    │   └── ejercicio-c/       # Capturas y contrato Pact
    ├── site/                  # Portfolio estático de evaluación
    ├── src/main/java/         # Comisiones, transacciones y pagos
    ├── src/test/java/         # JUnit 5, Mockito, Pact, WireMock, H2, Testcontainers
    └── pom.xml

## Alcance y límites conocidos

- Los importes del Ejercicio A son reglas didácticas, no una tarifa bancaria.
- El Ejercicio B comprueba los mismos ocho escenarios en H2 y en PostgreSQL; no afirma que los motores sean idénticos.
- El Ejercicio C no tiene proveedor real y su contrato no se ha verificado desde el lado proveedor.
- La captura 08 de B muestra el comando y el resumen de H2, mientras la pestaña de edición visible corresponde a una captura de A. No se retocó la imagen; para confirmar los resultados por motor, la documentación dirige a los XML Surefire y Failsafe.
- PostgreSQL requiere Docker operativo para la ejecución local con Testcontainers.
- Se observaron advertencias no bloqueantes por metadatos Maven/certificado, clases duplicadas de <code>org.json.JSONObject</code> y la integración opcional Arcmutate-Spring de PIT. No se cambiaron dependencias para ocultarlas.

## Uso de herramientas de IA

Se utilizaron **ChatGPT** y **Codex en VS Code** como herramientas de apoyo para analizar la consigna y la rúbrica, planificar, revisar código y pruebas, diagnosticar errores, modificar archivos y preparar documentación.

El estudiante revisó las propuestas, ejecutó y comprobó las pruebas, corrigió evidencias y tomó las decisiones finales: mantener los tres ejercicios en un proyecto Maven, ejecutar los mismos escenarios de persistencia en H2 y PostgreSQL, no realizar pagos reales y declarar que no existe un proveedor Pact para verificar. Las herramientas de IA no sustituyeron la revisión de los resultados ni la aceptación de las decisiones técnicas.

## Referencias oficiales

- [Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/reference/)
- [JUnit 5](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito](https://site.mockito.org/)
- [PIT](https://pitest.org/quickstart/maven/)
- [Pact Consumer Testing](https://docs.pact.io/implementation_guides/jvm/consumer/junit5)
- [WireMock](https://wiremock.org/docs/)
- [GitHub Pages con Actions](https://docs.github.com/pages/getting-started-with-github-pages/using-custom-workflows-with-github-pages)
