# Evidencias y entrega — plan de recopilacion

## Entregable esperado

Un archivo ZIP con **código fuente completo**, `pom.xml`, README con instrucciones reproducibles, capturas y reporte o resumen de PIT, contrato Pact generado y explicaciones requeridas. GitHub puede ser un respaldo, **no una exigencia** explícita de la rúbrica. No se pide Word ni frontend.

## Evidencias previstas (NO generadas todavia)

| Archivo sugerido | Qué demuestra | Fase |
|---|---|---|
| `01-entorno-java-maven.png` | JDK 17 / Maven correctos | 1 |
| `02-arranque-contexto.png` | Prueba `PaymentTestLabApplicationTest` | 1 |
| `03-unitarias-a.png` | Bordes, redondeo y negativos en verde | 2 |
| `04-pit-inicial.png` | Mutaciones al correr PIT | 2 |
| `05-pit-mejorado.png` | Nuevas pruebas contra mutantes vivos | 2 |
| `06-integracion-h2.png` | Consultas H2 en verde | 3 |
| `07-integracion-postgres.png` | Mismas consultas en contenedor PostgreSQL | 3 |
| `08-pact-contratos.png` | Pact consumidor éxito y error | 4 |
| `09-wiremock.png` | API simulada con ambos resultados | 4 |
| `10-ejecucion-final.png` | Comando global y resultados finales | 5 |

Guardar solo capturas verdaderas, de la versión realmente entregada. **El ZIP de fase 1 no incluye estas capturas porque todavía no se ejecutaron las pruebas correspondientes.**

## Checklist de máxima puntuacion

- [ ] Ejercicio A (3,5): cada límite (antes, justo, después), montos negativos, redondeo, nombres descriptivos, AAA, informe PIT analizado y mutantes abordados.
- [ ] Ejercicio B (3): intervalo antes/en/entre/después y mismos casos H2/PostgreSQL, comparación de motores.
- [ ] Ejercicio C (2,5): Pact éxito y error, WireMock dos respuestas con pruebas reales, verificación del consumidor y explicación para proveedor.
- [ ] Entrega (1): un comando reproducible, capturas en verde, reporte PIT, declaración de IA específica.

## Declaración de IA — plantilla a actualizar al final

Herramienta: ChatGPT. Usos: análisis de rúbrica, planificación, ayuda en diseño y borrador inicial del código y pruebas. Verificación y modificaciones propias: **registrar los cambios reales realizados durante las fases 2 a 6**. No afirmar ejecución, revisión manual o modificaciones que no hayan ocurrido.
