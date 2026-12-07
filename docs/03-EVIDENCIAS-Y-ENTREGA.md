# Evidencias y entrega

## Ejercicio A: evidencias disponibles

El paquete actual está en [`evidencias/ejercicio-a/`](../evidencias/ejercicio-a/README.md). Se inspeccionaron visualmente las siete capturas; se mantienen sin modificar.

| Archivo | Contenido observado | Alcance y límites |
|---|---|---|
| [`01-pruebas-junit.png`](../evidencias/ejercicio-a/01-pruebas-junit.png) | Terminal con `mvn clean test`, 17 pruebas, 0 fallos/errores/omisiones y `BUILD SUCCESS`. | Demuestra el resumen de la suite, no el detalle de cada caso. |
| [`02-pruebas-mockito.png`](../evidencias/ejercicio-a/02-pruebas-mockito.png) | Editor con `CommissionServiceTest`, `@Mock CommissionRateProvider` y la inyección del mock en `new CommissionService(rateProvider)`; la terminal muestra 8 pruebas aprobadas. | Demuestra el mock, la inyección y el resultado. No se ven llamadas a `verify`. |
| [`03-pit-resumen.png`](../evidencias/ejercicio-a/03-pit-resumen.png) | Índice PIT: 2 clases, 20/20 líneas y 11/11 mutaciones cubiertas. | También muestra un aviso informativo sobre el plugin Spring de Arcmutate, sin fallo del informe. |
| [`04-pit-detalle-clases.png`](../evidencias/ejercicio-a/04-pit-detalle-clases.png) | Resumen del paquete con métricas por clase: `CommissionService` 4/4 mutantes y `TieredCommissionRateProvider` 7/7. | Complementa el índice con el desglose por clase. |
| [`05-pruebas-limites.png`](../evidencias/ejercicio-a/05-pruebas-limites.png) | Editor con los ocho montos parametrizados (`0.00`, `0.01`, `99.99`, `100.00`, `100.01`, `499.99`, `500.00`, `500.01`) y sus tasas; la terminal muestra 8 pruebas aprobadas. | Los valores y el resultado son legibles en la captura. |
| [`06-pit-mutantes-commission-service.png`](../evidencias/ejercicio-a/06-pit-mutantes-commission-service.png) | Detalle PIT de `CommissionService.java`: los 4 mutantes aparecen como `KILLED`. | Evidencia mutation testing, no una ejecución normal aislada de Mockito. |
| [`07-pit-mutantes-rate-provider.png`](../evidencias/ejercicio-a/07-pit-mutantes-rate-provider.png) | Detalle PIT de `TieredCommissionRateProvider.java`: los 7 mutantes aparecen como `KILLED`. | Evidencia mutation testing y de la tabla de tasas. |

## Informe PIT copiado

Se conserva el informe completo en [`evidencias/ejercicio-a/informe-pit/`](../evidencias/ejercicio-a/informe-pit/index.html). El [`índice HTML`](../evidencias/ejercicio-a/informe-pit/index.html) presenta el resumen y enlaza los detalles de paquete y clase. El [`XML de mutaciones`](../evidencias/ejercicio-a/informe-pit/mutations.xml) permite revisar estado, clase, método y prueba que eliminó cada mutante. El informe registra 11 mutantes eliminados, 0 supervivientes, 0 sin cobertura, 100 % de cobertura de mutaciones y 20/20 líneas.

## Ejercicio B: resultados disponibles

La misma batería de ocho casos pasó con H2 y PostgreSQL mediante Testcontainers. Los XML locales registran 8/8 pruebas aprobadas por motor y, para `mvn clean verify`, 33 aprobadas: 25 Surefire (16 de A, 8 de H2 y 1 de contexto Spring) y 8 Failsafe, sin fallos, errores ni omisiones. La imagen configurada es `postgres:16-alpine`; los XML no identifican el parche exacto del servidor. El [README de evidencias B](../evidencias/ejercicio-b/README.md) detalla los reportes y las capturas existentes.

El paquete B incluye tres capturas auténticas: [`08-pruebas-h2.png`](../evidencias/ejercicio-b/08-pruebas-h2.png) muestra la ejecución H2, SQL y ocho pruebas aprobadas, pero no el nombre o versión del motor; [`09-pruebas-postgresql.png`](../evidencias/ejercicio-b/09-pruebas-postgresql.png) muestra la clase PostgreSQL, ocho aprobadas y BUILD SUCCESS de Failsafe, pero no el arranque del contenedor ni la versión exacta; [`10-configuracion-testcontainers.png`](../evidencias/ejercicio-b/10-configuracion-testcontainers.png) muestra las anotaciones, la etiqueta `postgres:16-alpine` y las propiedades dinámicas.

## Evidencias pendientes

- El Ejercicio C sigue pendiente: faltan las pruebas Pact y WireMock y sus evidencias de contratos.
- Falta la validación integral con PIT cuando el Ejercicio C esté implementado; no se afirma que `mvn clean verify pitest:mutationCoverage` haya pasado para el estado final A+B+C.

## Entregable y declaración de IA

El entregable final requiere código fuente, instrucciones reproducibles, evidencias reales, reportes y los artefactos que pida la rúbrica. No se requieren Word ni frontend.

Se utilizó ChatGPT para analizar la rúbrica, planificar y apoyar el diseño, la implementación, las pruebas y la documentación de los ejercicios A y B. Los resultados citados corresponden a ejecuciones y reportes observados; el Ejercicio C y sus resultados permanecen pendientes.
