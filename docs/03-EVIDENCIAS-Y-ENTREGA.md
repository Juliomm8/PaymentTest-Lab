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

En la validación de la fase A+B, la misma batería de ocho casos pasó con H2 y PostgreSQL mediante Testcontainers. Los XML de esa ejecución registraron 8/8 pruebas aprobadas por motor y `mvn clean verify` con 33 aprobadas: 25 Surefire (16 de A, 8 de H2 y 1 de contexto Spring) y 8 Failsafe, sin fallos, errores ni omisiones. La imagen configurada fue `postgres:16-alpine`; los XML no identificaban el parche exacto del servidor. El [README de evidencias B](../evidencias/ejercicio-b/README.md) conserva esos resultados y las capturas de la fase.

El paquete B incluye tres capturas auténticas: [`08-pruebas-h2.png`](../evidencias/ejercicio-b/08-pruebas-h2.png) muestra el comando `TransactionRepositoryH2Test`, SQL y ocho pruebas aprobadas; la pestaña del editor de VS Code que permanece abierta pertenece a una captura anterior de A, así que la imagen combina contextos y los XML son la referencia del motor; [`09-pruebas-postgresql.png`](../evidencias/ejercicio-b/09-pruebas-postgresql.png) muestra la clase PostgreSQL, ocho aprobadas y BUILD SUCCESS de Failsafe, pero no el inicio del contenedor ni la versión exacta; [`10-configuracion-testcontainers.png`](../evidencias/ejercicio-b/10-configuracion-testcontainers.png) muestra las anotaciones, la etiqueta `postgres:16-alpine` y las propiedades dinámicas.

## Ejercicio C: capturas, contrato y resultados

Los cinco PNG y el contrato JSON están presentes en [`evidencias/ejercicio-c/`](../evidencias/ejercicio-c/README.md). La inspección visual de las capturas encontró estas correspondencias:

| Captura | Contenido observado | Alcance |
|---|---|---|
| [`11-pact-consumer.png`](../evidencias/ejercicio-c/11-pact-consumer.png) | Terminal ejecutando `mvn "-Dtest=PaymentGatewayClientPactTest" test`; muestra 1 prueba aprobada, 0 fallos, 0 errores y `BUILD SUCCESS`. | Evidencia la prueba Pact Consumer y la escritura del contrato. |
| [`12-contrato-pact-aprobado.png`](../evidencias/ejercicio-c/12-contrato-pact-aprobado.png) | Contrato JSON con consumer `PaymentTestLab`, solicitud `TX-001` y respuesta aprobada HTTP 200. | Evidencia la interacción de aprobación. |
| [`13-contrato-pact-rechazado.png`](../evidencias/ejercicio-c/13-contrato-pact-rechazado.png) | Contrato JSON con respuesta HTTP 422, `PAYMENT_DECLINED` y `Pago rechazado`. | Evidencia la interacción de rechazo. |
| [`14-pruebas-wiremock.png`](../evidencias/ejercicio-c/14-pruebas-wiremock.png) | Salida de `PaymentGatewayClientWireMockTest`: 2 pruebas aprobadas, sin fallos ni errores, `BUILD SUCCESS`. | Evidencia los escenarios WireMock. |
| [`15-validacion-integral.png`](../evidencias/ejercicio-c/15-validacion-integral.png) | Terminal ejecutando `mvn clean verify`; muestra 8 pruebas Failsafe de PostgreSQL aprobadas y `BUILD SUCCESS`. | Evidencia la validación integral. El conteo Surefire y el total de 36 pruebas se consultan en los XML. |

Los XML actuales registran 28 pruebas Surefire y 8 Failsafe: 36 en total, con 0 fallos, 0 errores y 0 omitidas. El contrato JSON contiene dos interacciones Pact V3 para `PaymentTestLab` y `PaymentGatewayProvider`: autorización HTTP 200 y rechazo HTTP 422. Las pruebas son del consumidor; no hay proveedor real ni se ha ejecutado verificación del lado proveedor. La captura 15 muestra la ejecución integral y el resultado de Failsafe; el desglose completo de Surefire/Failsafe está en los XML. La descripción detallada está en el [README de evidencias C](../evidencias/ejercicio-c/README.md).

Una ejecución anterior documentada de `mvn clean verify pitest:mutationCoverage` está registrada como aprobada para A+B+C; PIT eliminó 11/11 mutantes de las clases del Ejercicio A.

## Sitio de presentación en GitHub Pages

El portfolio estático de evaluación se mantiene en <code>site/</code> y agrupa los resultados, ejercicios, 15 capturas, informe PIT, contrato Pact, documentación y registro de incidencias. La galería ofrece búsqueda, filtros y un visor con teclado; el diseño se adapta a escritorio y móvil. El workflow independiente <code>.github/workflows/pages.yml</code> empaqueta esos archivos y despliega <code>feature/github-pages-showcase</code> para revisión y <code>main</code> después de su integración. El despliegue de esta rama está disponible en [el sitio publicado](https://juliomm8.github.io/PaymentTest-Lab/). El sitio no introduce interfaz ni dependencias en la aplicación Spring.
## Entregable y declaración de IA

El entregable final reúne código fuente, instrucciones reproducibles, evidencias reales, reportes y los artefactos que pida la rúbrica. La aplicación Spring no incorpora frontend; el sitio estático de presentación se mantiene aparte en <code>site/</code> y se publica con el workflow de GitHub Pages.

Se utilizaron ChatGPT y Codex en VS Code. ChatGPT apoyó el análisis de la consigna y la rúbrica, la planificación, la revisión técnica, el diagnóstico y la documentación. Codex apoyó la inspección y modificación del repositorio, la implementación, la ejecución de pruebas y las operaciones Git.

El estudiante revisó las propuestas, ejecutó y comprobó las pruebas, validó las capturas y decidió mantener los ejercicios como módulos de un único proyecto Maven, reutilizar la misma batería de ocho casos para H2 y PostgreSQL, evitar pagos reales y declarar la ausencia de un proveedor Pact. También corrigió las capturas 11 y 15 después de detectar que la primera no mostraba Pact Consumer y que la segunda duplicaba la evidencia WireMock. Las decisiones finales y la aceptación de resultados se hicieron después de revisar las pruebas y evidencias.

Los resultados citados corresponden a ejecuciones y reportes observados. La verificación real del proveedor Pact queda fuera del alcance porque no existe un servicio proveedor en el proyecto.

## Incidencias encontradas y resueltas

El historial de errores de entorno, comandos, advertencias y correcciones de evidencias se encuentra en [docs/04-INCIDENCIAS-Y-RESOLUCIONES.md](04-INCIDENCIAS-Y-RESOLUCIONES.md).
