# Diseño técnico — PaymentTest Lab

**Fase:** 3 de 6. **Estado:** Ejercicios A y B implementados y verificados; C pendiente.

## 1. Alcance y arquitectura

El proyecto resuelve una práctica sobre **estrategias de pruebas**. Su objetivo no es operar pagos reales ni publicar una plataforma bancaria. Los tres contextos funcionales están relacionados temáticamente pero se mantienen independientes para poder examinar cada tipo de prueba por separado.

**Estilo:** monolito modular de un único artefacto Maven, organizado por funciones (`commissions`, `transactions`, `payments`) y sin comunicación de red entre módulos. Es más pequeño y reproducible que tres microservicios, y evita agregar un frontend no solicitado.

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

No existe todavía controller REST propio, backend desplegado ni frontend.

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

## 4. Ejercicio C — PaymentGatewayClient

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

**Respuesta de éxito propuesta (HTTP 200):**

```json
{
  "authorizationId": "AUTH-001",
  "status": "APPROVED"
}
```

**Respuesta de rechazo de negocio propuesta (HTTP 422):**

```json
{
  "code": "PAYMENT_DECLINED",
  "message": "Pago rechazado"
}
```

El cliente HTTP será `PaymentGatewayClient` con URL base configurable y modelos de solicitud/respuesta. **Pact** registrará y verificará dos interacciones del consumidor (éxito/rechazo); **WireMock** simulará ambas respuestas en pruebas independientes que ejecuten el cliente real. Documentaremos cómo el proveedor debería verificar el archivo Pact, sin fingir que se verificó un proveedor real inexistente.

## 5. Política de pruebas reproducibles

- Los nombres `*Test.java` se ejecutan con Surefire en `mvn test`.
- Los nombres `*IT.java` se ejecutan con Failsafe en `mvn verify`.
- Las pruebas de PostgreSQL pertenecen a integración y necesitan Docker activo.
- PIT solo muta clases de `commissions` y genera informe HTML/XML.
- Meta final: `mvn clean verify pitest:mutationCoverage` cuando las fases A, B, C estén completas.
- Ningún resultado, porcentaje o captura debe inventarse.

## 6. Exclusiones (revisables solo si sobra tiempo)

No se construyen frontend, login, microservicios, pagos reales, despliegue cloud ni panel administrativo. Podrá añadirse un frontend demostrativo **después** de aprobar todos los criterios de la rúbrica, sin cambiar las pruebas obligatorias.

## 7. Riesgos / comprobaciones

1. La fase 1 se validó con JDK 17.0.20.1 y Maven 3.10.0. El Ejercicio A se verificó con 17 pruebas y PIT (11/11 mutantes eliminados); el Ejercicio B aprobó H2 y PostgreSQL real con ocho pruebas compartidas por motor. La primera ejecución en otro equipo puede requerir descargar dependencias. El Ejercicio C sigue pendiente.
2. Las pruebas de PostgreSQL necesitan Docker operativo; la ejecución documentada usó Docker Desktop 29.6.1.
3. Si surgen conflictos de librerías Pact/WireMock al ejecutar la fase C, se resolverán con resultados reales, no con versiones arbitrarias.
4. El Ejercicio A cuenta con capturas y un informe PIT incluido en `evidencias/ejercicio-a/`; B tiene tres capturas en `evidencias/ejercicio-b/`. Las capturas de ejecución no muestran explícitamente la versión del motor; la captura de configuración muestra la etiqueta de imagen `postgres:16-alpine`, pero no acredita el parche exacto usado. El Ejercicio C aún requiere sus pruebas y evidencias.
