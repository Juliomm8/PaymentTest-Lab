# Evidencias del Ejercicio A

## Capturas existentes, inspeccionadas visualmente

| Archivo | Qué muestra realmente | Observación |
|---|---|---|
| [`01-pruebas-junit.png`](01-pruebas-junit.png) | Salida de `mvn clean test`: 17 pruebas, 0 fallos, 0 errores, 0 omitidas y `BUILD SUCCESS`. | Resumen de suite; no lista todos los casos. |
| [`02-pruebas-mockito.png`](02-pruebas-mockito.png) | Editor con `CommissionServiceTest`, `@Mock CommissionRateProvider` y la inyección del mock en `new CommissionService(rateProvider)`; la terminal muestra `mvn "-Dtest=CommissionServiceTest" test` con 8 pruebas aprobadas. | La captura demuestra el mock y la inyección en el servicio real; no se ven llamadas a `verify`. |
| [`03-pit-resumen.png`](03-pit-resumen.png) | Índice PIT con 2 clases, 20/20 líneas, 11/11 mutaciones y 11/11 test strength. | Se ve un aviso informativo de plugin Spring de Arcmutate; el resumen PIT está en 100 %. |
| [`04-pit-detalle-clases.png`](04-pit-detalle-clases.png) | Resumen de paquete/clases: `CommissionService` tiene 4/4 mutantes y 9/9 líneas; `TieredCommissionRateProvider`, 7/7 mutantes y 11/11 líneas. | Desglose por clase. |
| [`05-pruebas-limites.png`](05-pruebas-limites.png) | Editor con los ocho montos parametrizados (`0.00`, `0.01`, `99.99`, `100.00`, `100.01`, `499.99`, `500.00`, `500.01`) y sus tasas; la terminal muestra 8 pruebas aprobadas. | Los valores y el resultado son legibles en la captura. |
| [`06-pit-mutantes-commission-service.png`](06-pit-mutantes-commission-service.png) | Página PIT de `CommissionService.java`; los 4 mutantes aparecen como `KILLED`. | Es mutation testing, no un reporte de interacciones Mockito. |
| [`07-pit-mutantes-rate-provider.png`](07-pit-mutantes-rate-provider.png) | Página PIT de `TieredCommissionRateProvider.java`; los 7 mutantes aparecen como `KILLED`. | Es mutation testing por clase. |

## Pruebas unitarias y Mockito

Las pruebas unitarias ejecutan el comportamiento normal y comparan resultados esperados. `TieredCommissionRateProviderTest` verifica las ocho tasas; `CommissionServiceTest` verifica cálculos, redondeo, valores inválidos e interacciones. En `CommissionServiceTest`, Mockito simula solo `CommissionRateProvider`; `CommissionService` es real.

En PowerShell, las pruebas del Ejercicio A se pueden ejecutar con:

```powershell
mvn "-Dtest=TieredCommissionRateProviderTest,CommissionServiceTest" test
mvn clean test
```

La suite completa registrada tuvo 17 pruebas aprobadas: 16 del Ejercicio A y 1 de contexto Spring.

## Mutation testing con PIT

PIT modifica bytecode para comprobar si las pruebas detectan cambios deliberados; es distinto de las pruebas unitarias normales y de la cobertura de líneas. El comando que genera el reporte es:

```powershell
mvn pitest:mutationCoverage
```

El resultado registrado generó 11 mutantes y eliminó los 11: 0 supervivientes, 0 sin cobertura y 0 equivalentes. La cobertura de mutaciones fue 100 % (11/11); las dos clases analizadas cubrieron 20/20 líneas (100 %).

## Consultar el informe PIT incluido

- Abre el [resumen HTML](informe-pit/index.html) en un navegador para ver las métricas globales y entrar al desglose del paquete.
- Abre [`com.paymenttestlab.commissions/index.html`](informe-pit/com.paymenttestlab.commissions/index.html) para comparar las dos clases.
- Revisa [`mutations.xml`](informe-pit/mutations.xml) para los estados y pruebas que eliminaron cada mutante.
- Las páginas [`CommissionService.java.html`](informe-pit/com.paymenttestlab.commissions/CommissionService.java.html) y [`TieredCommissionRateProvider.java.html`](informe-pit/com.paymenttestlab.commissions/TieredCommissionRateProvider.java.html) muestran los mutantes por clase.
- El CSS y todos los HTML están dentro de `informe-pit/`; conserva los enlaces relativos del informe.

La carpeta contiene la copia completa disponible del informe PIT: índice, XML, CSS y páginas HTML de detalle. Los PNG son capturas existentes sin modificación. La captura `02-pruebas-mockito.png` no muestra verificaciones con `verify`; la documentación describe únicamente el mock, su inyección y las ocho pruebas aprobadas que sí son visibles.
