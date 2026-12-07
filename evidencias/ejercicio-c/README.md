# Evidencias del Ejercicio C — Pact y WireMock

## Qué verifica cada herramienta

**Pact** registra las expectativas del consumidor en un contrato compartible. La prueba ejecuta `PaymentGatewayClient` contra el MockServer de Pact y genera un JSON con dos interacciones de HTTP: autorización aprobada y rechazo. Pact permite que un proyecto proveedor use después ese contrato para verificar que implementa las respuestas esperadas.

**WireMock** levanta un servidor HTTP local efímero para simular respuestas durante pruebas de cliente. Estas pruebas verifican la petición HTTP, el Content-Type, el cuerpo JSON y cómo el cliente procesa cada respuesta. WireMock no crea un contrato compartible ni verifica un proveedor.

Ambas herramientas usan el cliente real `PaymentGatewayClient`; no se conecta a una pasarela real. El cliente se configura con `payment.gateway.base-url`, que acepta la variable `PAYMENT_GATEWAY_BASE_URL` y usa `http://localhost:8089` como valor predeterminado local.

## Interacciones y pruebas

| Escenario | Solicitud | Respuesta simulada | Comportamiento esperado |
|---|---|---|---|
| Aprobación | `TX-001`, `120.00`, `USD` | HTTP 200, `AUTH-001`, `APPROVED` | Devuelve `PaymentAuthorizationResponse` con esos datos |
| Rechazo | `TX-002`, `120.00`, `USD` | HTTP 422, `PAYMENT_DECLINED`, `Pago rechazado` | Lanza `PaymentDeclinedException`, conservando código y mensaje |

`PaymentGatewayClientPactTest` contiene una prueba de consumidor que envía las dos solicitudes al mock server de Pact, comprueba la respuesta exitosa y valida la excepción del rechazo. El contrato usa la especificación Pact V3 y reúne las dos interacciones bajo consumer `PaymentTestLab` y provider `PaymentGatewayProvider`.

`PaymentGatewayClientWireMockTest` contiene dos pruebas independientes. Cada una inicia WireMock en un puerto dinámico, configura la respuesta de su escenario, ejecuta el cliente real y verifica método POST, ruta `/payments/authorize`, `Content-Type: application/json` y cuerpo JSON. WireMock se detiene después de cada caso.

## Contrato generado

El JSON se escribe automáticamente durante la prueba Pact en [`contratos/PaymentTestLab-PaymentGatewayProvider.json`](contratos/PaymentTestLab-PaymentGatewayProvider.json). Maven Surefire define `pact.rootDir` para esa ruta; el archivo no se mantiene manualmente.

El contrato permite al proveedor comparar sus respuestas reales con los dos ejemplos pactados. Para realizar esa verificación cuando exista un proveedor, su proyecto debe cargar este JSON con el verificador Pact del lado proveedor, preparar los estados `la transacción TX-001 puede autorizarse` y `la transacción TX-002 debe rechazarse`, ejecutar el verificador contra su endpoint y conservar el resultado. **Ese proceso no se ha ejecutado:** el repositorio no contiene una implementación ni un endpoint de proveedor.

## Contrato y resultados observados

El contrato JSON generado contiene dos interacciones y metadatos de consumer `PaymentTestLab`, provider `PaymentGatewayProvider`, Pact Specification V3 y Pact JVM 4.6.20. La interacción `TX-001` corresponde a HTTP 200 con `AUTH-001` y `APPROVED`; `TX-002` corresponde a HTTP 422 con `PAYMENT_DECLINED` y `Pago rechazado`. El archivo se genera durante la prueba Pact; no representa una verificación ejecutada por el proveedor.

Los reportes XML actuales registran 3 pruebas C aprobadas (1 Pact y 2 WireMock), 28 pruebas Surefire y 8 Failsafe, para 36 en la ejecución integral. Todas registran 0 fallos, 0 errores y 0 omitidas. Surefire suma 16 de A, 8 de H2, 1 de contexto Spring y 3 de C; Failsafe registra 8 de PostgreSQL/Testcontainers. En una ejecución PIT anterior documentada, `mvn clean verify pitest:mutationCoverage` terminó en BUILD SUCCESS y PIT eliminó 11/11 mutantes en las clases de comisiones de A.

Los XML de Surefire y Failsafe se encuentran en `target/surefire-reports/` y `target/failsafe-reports/`; PIT escribe su informe en `target/pit-reports/index.html`. `target/` está excluida de Git. En ejecuciones previas se observaron advertencias no bloqueantes por metadatos Maven/certificado, clases `org.json` duplicadas y la integración opcional Arcmutate-Spring de PIT; no impidieron los resultados documentados.

## Capturas disponibles y revisión visual

| Archivo | Qué muestra | Resultado y límite |
|---|---|---|
| [`11-pact-consumer.png`](11-pact-consumer.png) | Terminal con `mvn "-Dtest=PaymentGatewayClientPactTest" test` y la clase Pact Consumer. | Muestra 1 prueba aprobada, 0 fallos, 0 errores y `BUILD SUCCESS`; el log indica que Pact escribe el contrato. |
| [`12-contrato-pact-aprobado.png`](12-contrato-pact-aprobado.png) | El contrato JSON con consumer `PaymentTestLab`, la solicitud `TX-001` y la respuesta de aprobación HTTP 200. | Evidencia la interacción aprobada; el archivo JSON incluye también la interacción de rechazo. |
| [`13-contrato-pact-rechazado.png`](13-contrato-pact-rechazado.png) | El contrato JSON con la respuesta HTTP 422, código `PAYMENT_DECLINED` y mensaje `Pago rechazado`. | Evidencia la interacción rechazada; no es una ejecución de verificación del proveedor. |
| [`14-pruebas-wiremock.png`](14-pruebas-wiremock.png) | La salida de `PaymentGatewayClientWireMockTest`. | Muestra 2 pruebas aprobadas, 0 fallos, 0 errores y `BUILD SUCCESS`. |
| [`15-validacion-integral.png`](15-validacion-integral.png) | Terminal con el comando `mvn clean verify` y la finalización de Failsafe. | Muestra 8 pruebas PostgreSQL aprobadas y `BUILD SUCCESS`; el total global de 36 y el resumen Surefire se consultan en los XML. |

La captura 15 evidencia el comando de validación integral y el resultado satisfactorio de Failsafe. Los XML actuales completan la evidencia con 28 pruebas Surefire y 8 Failsafe: 36 en total, sin fallos, errores ni omisiones.

## Comandos para reproducir los resultados

En PowerShell, desde la raíz del proyecto:

```powershell
mvn "-Dtest=PaymentGatewayClientPactTest,PaymentGatewayClientWireMockTest" test
mvn test
docker info
mvn clean verify
mvn clean verify pitest:mutationCoverage
```

