# Diseño técnico — PaymentTest Lab

**Estado de entrega:** Ejercicios A, B y C implementados y verificados mediante sus pruebas. No se dispone de un proveedor real para verificar el contrato Pact.

## 1. Alcance y arquitectura

El proyecto resuelve una práctica sobre **estrategias de pruebas**. Su objetivo no es operar pagos reales ni publicar una plataforma bancaria. Los tres contextos funcionales están relacionados temáticamente pero se mantienen independientes para poder examinar cada tipo de prueba por separado.

**Estilo:** monolito modular de un único artefacto Maven, organizado por funciones (<code>commissions</code>, <code>transactions</code>, <code>payments</code>) y sin comunicación de red entre módulos. La aplicación Spring no incorpora interfaz de usuario ni frontend; el sitio estático de <code>site/</code> es una presentación separada para GitHub Pages y no forma parte del runtime Java.

| Paquete | Responsabilidad | Límite externo | Prueba exigida |
|---|---|---|---|
| `commissions` | Calcular comisiones de acuerdo con tramos monetarios | Sin red / BD | JUnit, Mockito, PIT |
| `transactions` | Persistir transacciones y consultar por intervalo temporal | H2 y PostgreSQL | @DataJpaTest, Testcontainers |
| `payments` | Consumir una API externa de autorización | HTTP simulado, nunca pagos reales | Pact, WireMock |

### Flujo conceptual (no representa una integración obligatoria)

```text
                  PaymentTest Lab
  +------------------+--------------------+----------------------+
  | commissions      | transactions       | payments             |
  | calcular tarifa  | consultar fechas   | enviar autorizacion |
  +------------------+--------------------+----------------------+
        |                    |                       |
    JUnit/Mockito          H2/Postgres             Pact/WireMock
       PIT                Testcontainers          API simulada
```

La aplicación Spring no expone controller REST propio ni interfaz de usuario. El sitio <code>site/</code> presenta documentación y evidencias en GitHub Pages; no agrega funcionalidad a la aplicación.

## 2. Ejercicio A — CommissionService

### Reglas implementadas

Se acuerda una tabla **didáctica** de ejemplo, no una regla bancaria real:

| Monto bruto `amount` | Tasa aplicada |
|---|---:|
| `0 <= amount <= 100.00` | 2.00 % |
| `100.00 < amount <= 500.00` | 1.50 % |
| `amount > 500.00` | 1.00 % |

La tasa **se aplica al monto total**, no de forma marginal por segmentos. La comisión es `amount × rate` y se redondea a **2 decimales con `RoundingMode.HALF_UP`**. Acepta cero (comisión cero); rechaza negativos y `null` con excepción de argumento inválido. Para importes monetarios se usa `BigDecimal` (no `double`).

**Responsabilidades implementadas:**

- `CommissionRateProvider.rateFor(BigDecimal amount)`: contrato de consulta para un monto previamente validado, no nulo y no negativo. `CommissionService` valida antes de invocarlo.
- `TieredCommissionRateProvider`: compara con `BigDecimal.compareTo()` y devuelve la tasa de uno de los tres tramos.
- `CommissionService.calculateCommission(BigDecimal amount)`: rechaza `null` y negativos con `IllegalArgumentException`, acepta cero, consulta una vez al proveedor, aplica la tasa al monto completo y redondea con `setScale(2, RoundingMode.HALF_UP)`.

Los importes, límites y tasas se representan con `BigDecimal`; no se usa aritmética `double`/`float`. `TieredCommissionRateProviderTest` comprueba las tasas en ocho puntos de los tramos. `CommissionServiceTest` prueba el cálculo real, redondeo, validación y las interacciones con Mockito; el mock sustituye solo al proveedor. **Nunca se sustituye el cálculo bajo prueba por un mock.**

## 3. Ejercicio B — TransactionRepository (implementado y verificado)

La entidad JPA `Transaction` se mapea a `transactions` y contiene:

| Campo | Tipo | Significado |
|---|---|---|
| `id` | `Long` | Clave primaria con `GenerationType.IDENTITY` |
| `occurredAt` | `LocalDateTime` | Fecha/hora no nula de la transacción |
| `amount` | `BigDecimal` | Monto en USD, precisión 19 y escala 2 |

`TransactionRepository` extiende `JpaRepository<Transaction, Long>` y define `findByOccurredAtBetweenOrderByOccurredAtAsc(start, end)`, que expresa un intervalo **inclusivo** `[start, end]` y orden ascendente.

`TransactionRepositoryTestSupport` prepara T3, T0, T2, T4 y T1 en ese orden no cronológico y proporciona los mismos ocho casos a las dos clases concretas. Verifica límites, exclusión de los registros contiguos, orden y los IDs autogenerados, además de intervalos sin coincidencias y con inicio posterior al fin. `TransactionRepositoryH2Test` usa `@DataJpaTest` con H2 en memoria. `TransactionRepositoryPostgresIT` usa `@DataJpaTest`, Testcontainers y `postgres:16-alpine`, con `@AutoConfigureTestDatabase(replace = NONE)` y propiedades JDBC obtenidas directamente del contenedor. Surefire ejecuta H2; Failsafe ejecuta la clase `*IT` durante `verify`. H2 es una base real separada de PostgreSQL, no usa modo de compatibilidad.

**Resultados observados en los reportes XML:** H2 aprobó 8/8 pruebas y PostgreSQL con Testcontainers aprobó las mismas 8/8. `mvn clean verify` terminó en BUILD SUCCESS con 33 pruebas: 25 Surefire (16 de A, 8 de H2 y 1 de contexto Spring) y 8 Failsafe para PostgreSQL, sin fallos, errores ni omisiones. La configuración fija la etiqueta `postgres:16-alpine`; los reportes XML no registran el parche exacto de la versión del servidor. Las tres capturas disponibles y sus límites se describen en [`evidencias/ejercicio-b/README.md`](../evidencias/ejercicio-b/README.md).

## 4. Ejercicio C — PaymentGatewayClient (implementado y verificado)

El consumidor emite una solicitud HTTP a un proveedor simulado, no a una pasarela real.

```http
POST /payments/authorize
Content-Type: application/json

{
  "transactionId": "TX-001",
  "amount": 120.00,
  "currency": "USD"
}
```

**Respuesta de éxito (HTTP 200):**

```json
{
  "authorizationId": "AUTH-001",
  "status": "APPROVED"
}
```

**Respuesta de rechazo de negocio (HTTP 422):**

```json
{
  "code": "PAYMENT_DECLINED",
  "message": "Pago rechazado"
}
```

`PaymentGatewayClient` construye un `RestClient` con el `RestClient.Builder` y el `ObjectMapper` configurados por Spring. La URL base se inyecta desde `payment.gateway.base-url`, cuyo valor predeterminado local es `http://localhost:8089` y que puede cambiarse con `PAYMENT_GATEWAY_BASE_URL`. El cliente envía JSON a `/payments/authorize`. HTTP 200 se convierte en `PaymentAuthorizationResponse`; HTTP 422 se deserializa a `PaymentDeclinedResponse` y lanza `PaymentDeclinedException`, que conserva el código y el mensaje. Los demás estados de error no tienen un manejador personalizado y conservan el comportamiento predeterminado de `RestClient`. No se implementaron reintentos ni se realizan llamadas a una pasarela real.

`PaymentAuthorizationRequest`, `PaymentAuthorizationResponse` y `PaymentDeclinedResponse` son records inmutables; el monto de solicitud es `BigDecimal`. `PaymentGatewayClientPactTest` usa Pact JUnit 5 y la DSL Java clásica en especificación V3, con una prueba que ejecuta las dos interacciones en el mock server de Pact. El contrato generado contiene la aprobación `TX-001` → `AUTH-001` y el rechazo `TX-002` → `PAYMENT_DECLINED`. Surefire configura `pact.rootDir` para escribirlo en `evidencias/ejercicio-c/contratos/PaymentTestLab-PaymentGatewayProvider.json`.

`PaymentGatewayClientWireMockTest` contiene dos pruebas independientes y crea un `WireMockServer` en puerto dinámico por prueba. Verifica método, ruta, `Content-Type`, JSON de solicitud, respuesta aprobada y excepción/datos del rechazo. Ambas herramientas apuntan a servidores simulados; no se llama al proveedor real. No hay un proyecto proveedor ni se ejecutó verificación del lado proveedor.

**Resultados observados:** los XML actuales registran 3/3 pruebas específicas de C aprobadas; Surefire registró 28 pruebas (16 de A, 8 de H2, 1 de contexto Spring y 3 de C) y Failsafe 8 de PostgreSQL, para 36 en `mvn clean verify`, sin fallos, errores ni omisiones. En una ejecución PIT anterior documentada, `mvn clean verify pitest:mutationCoverage` terminó en BUILD SUCCESS y PIT eliminó 11/11 mutantes en las clases del Ejercicio A (100 % de mutación, 20/20 líneas). El contrato está guardado en la ruta indicada. Las cinco capturas existen: la 11 muestra la prueba Pact aprobada; la 15 muestra `mvn clean verify`, 8 pruebas Failsafe aprobadas y `BUILD SUCCESS`. Esta última no muestra el resumen Surefire ni el total 36, que se comprueban en los XML. El README de evidencias detalla cada captura.

## 5. Política de pruebas reproducibles

- Los nombres `*Test.java` se ejecutan con Surefire en `mvn test`.
- Los nombres `*IT.java` se ejecutan con Failsafe en `mvn verify`.
- Las pruebas de PostgreSQL pertenecen a integración y necesitan Docker activo.
- PIT solo muta clases de `commissions` y genera informe HTML/XML.
- Validación integral ejecutada para A+B+C: `mvn clean verify pitest:mutationCoverage`.
- Ningún resultado, porcentaje o captura debe inventarse.

## 6. Exclusiones (revisables solo si sobra tiempo)

La aplicación Java no incluye login, microservicios, pagos reales, backend desplegado ni panel administrativo. Para presentar el trabajo se publica un sitio estático independiente en GitHub Pages; no se incorpora una interfaz al runtime Spring Boot ni se alteran las pruebas obligatorias.

## 7. Riesgos / comprobaciones

1. La fase 1 se validó con JDK 17.0.20.1 y Maven 3.10.0. A aprobó 16 casos propios y PIT eliminó 11/11 mutantes; B pasó ocho escenarios en cada motor. C pasó su prueba Pact y las dos pruebas WireMock. La primera ejecución en otro equipo puede requerir descargar dependencias.
2. Las pruebas de PostgreSQL necesitan Docker operativo; la ejecución documentada usó Docker Desktop 29.6.1.
3. Pact y WireMock usan las dependencias y versiones ya declaradas en `pom.xml`; no se duplicaron ni actualizaron.
4. El Ejercicio A tiene capturas y un informe PIT en `evidencias/ejercicio-a/`; B tiene tres capturas en `evidencias/ejercicio-b/`. La captura 08 muestra el comando y el resumen de `TransactionRepositoryH2Test`, pero la pestaña abierta del editor pertenece a una captura de A; se conserva esta advertencia de contexto y los XML siguen siendo la referencia para los resultados por motor. La captura 09 muestra PostgreSQL/Failsafe, pero no el parche exacto del servidor. C incluye el contrato Pact generado y cinco capturas de sus pruebas y resultados; la captura 15 muestra el cierre de Failsafe, mientras que los XML aportan el conteo global de Surefire y Failsafe. El contrato no se ha verificado contra un proveedor porque no existe uno en el proyecto.
5. Las ejecuciones mostraron advertencias no bloqueantes de metadatos Maven/certificado, clases `org.json` duplicadas y aviso de integración opcional PIT/Arcmutate con Spring; los comandos de validación terminaron correctamente.


## 8. Incidencias y trazabilidad

Las incidencias detectadas durante la compilación, las ejecuciones de Maven y la revisión de evidencias se registran con su diagnóstico, solución y efecto en [docs/04-INCIDENCIAS-Y-RESOLUCIONES.md](04-INCIDENCIAS-Y-RESOLUCIONES.md). Se distinguen los errores corregidos de las advertencias no bloqueantes y de las limitaciones que se declaran por transparencia.
