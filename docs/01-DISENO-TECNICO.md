# Diseño técnico — PaymentTest Lab

**Fase:** 2 de 6. **Estado:** Ejercicio A implementado y verificado; B y C pendientes.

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

## 3. Ejercicio B — TransactionRepository

**Entidad propuesta** `Transaction`:

| Campo | Tipo | Significado |
|---|---|---|
| `id` | `Long` | ID autogenerado |
| `occurredAt` | `LocalDateTime` | Fecha/hora de la transacción |
| `amount` | `BigDecimal` | Monto en USD |

**Contrato del repositorio:** `findByOccurredAtBetweenOrderByOccurredAtAsc(start, end)`; intervalo **inclusivo** `[start, end]`. Se usarán fechas fijas y la misma batería de datos y expectativas en H2 y en PostgreSQL. Para PostgreSQL se arrancará un contenedor temporal desde Testcontainers (sin una base instalada manualmente).

Pruebas previstas: interior del rango, exactamente en inicio, exactamente en fin, justo antes, justo después; verificar IDs y orden, no solo conteos; rango vacío y comportamiento definido si inicio es posterior al fin. No usar `MODE=PostgreSQL` en H2: la idea es comparar motores distintos.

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

1. La fase 1 se validó con JDK 17.0.20.1 y Maven 3.10.0. El Ejercicio A se verificó después con `mvn clean test` (17 pruebas aprobadas) y PIT (11/11 mutantes eliminados). La primera ejecución en otro equipo puede requerir descargar dependencias. Los ejercicios B/C siguen pendientes.
2. Los tests de PostgreSQL necesitan acceso operativo al motor Docker.
3. Si surgen conflictos de librerías Pact/WireMock al ejecutar la fase C, se resolverán con resultados reales, no con versiones arbitrarias.
4. El Ejercicio A cuenta con capturas y un informe PIT incluido en `evidencias/ejercicio-a/`; `02-pruebas-mockito.png` muestra `@Mock`, la inyección del proveedor simulado en el `CommissionService` real y ocho pruebas aprobadas. La captura no muestra verificaciones con `verify`. B y C aún requieren sus propias pruebas y evidencias.
