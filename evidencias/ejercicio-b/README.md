# Evidencias del Ejercicio B

## Implementación

- [`Transaction.java`](../../src/main/java/com/paymenttestlab/transactions/Transaction.java) mapea la entidad JPA `transactions`: ID `Long` autogenerado, `occurredAt` como `LocalDateTime` y monto `BigDecimal` con precisión 19 y escala 2.
- [`TransactionRepository.java`](../../src/main/java/com/paymenttestlab/transactions/TransactionRepository.java) extiende `JpaRepository` y declara `findByOccurredAtBetweenOrderByOccurredAtAsc(start, end)`. `Between` incluye los dos extremos y el nombre de la consulta establece orden ascendente.
- [`TransactionRepositoryTestSupport.java`](../../src/test/java/com/paymenttestlab/transactions/TransactionRepositoryTestSupport.java) contiene la batería común de ocho casos. Las pruebas guardan T3, T0, T2, T4 y T1, en un orden distinto al cronológico, y comparan los IDs generados.
- [`TransactionRepositoryH2Test.java`](../../src/test/java/com/paymenttestlab/transactions/TransactionRepositoryH2Test.java) ejecuta la batería con `@DataJpaTest` y H2 en memoria.
- [`TransactionRepositoryPostgresIT.java`](../../src/test/java/com/paymenttestlab/transactions/TransactionRepositoryPostgresIT.java) ejecuta los mismos métodos en un contenedor real `postgres:16-alpine`, registrado mediante Testcontainers y configurado con las propiedades JDBC del contenedor.

## Escenarios compartidos

La consulta usa el intervalo inclusivo `[2026-12-01T10:00:00, 2026-12-05T18:00:00]`. Las pruebas verifican que:

1. Solo se devuelvan T1, T2 y T3.
2. Se incluya el registro exactamente en el inicio.
3. Se incluya el registro exactamente en el fin.
4. Se excluyan T0, un segundo antes del inicio, y T4, un segundo después del fin.
5. Los resultados estén ordenados cronológicamente, aunque se insertaron en otro orden.
6. Los IDs devueltos sean los de T1, T2 y T3 guardados en la preparación.
7. Una búsqueda sin coincidencias devuelva una lista vacía.
8. Una búsqueda con inicio posterior al fin devuelva una lista vacía.

## Comandos reproducibles en PowerShell

```powershell
mvn -Dtest=TransactionRepositoryH2Test test
docker info
mvn "-Dit.test=TransactionRepositoryPostgresIT" verify
mvn clean verify
```

La propiedad `-Dit.test` se pasa entre comillas en PowerShell para que Maven reciba el argumento completo. Failsafe ejecuta `*IT` durante `verify`.

## Capturas disponibles

- [`08-pruebas-h2.png`](08-pruebas-h2.png): muestra la ejecución de `TransactionRepositoryH2Test`, el SQL generado por Hibernate y ocho pruebas aprobadas. La línea de comando visible en la parte superior menciona TransactionRepositoryPostgresIT y verify; esa discrepancia hace que la captura sea ambigua y no demuestre por sí sola qué motor generó el resultado. Los XML Surefire y Failsafe son la fuente para distinguir los resultados por motor.
- [`09-pruebas-postgresql.png`](09-pruebas-postgresql.png): muestra la ejecución de `TransactionRepositoryPostgresIT`, ocho pruebas aprobadas y `BUILD SUCCESS` de Failsafe. No muestra el inicio del contenedor ni la versión exacta del servidor.
- [`10-configuracion-testcontainers.png`](10-configuracion-testcontainers.png): muestra `@DataJpaTest`, `@Testcontainers`, `@Container`, `PostgreSQLContainer`, la imagen configurada `postgres:16-alpine` y `@DynamicPropertySource` con las propiedades JDBC del contenedor.

Las capturas de ejecución demuestran sus resultados visibles; la de configuración acredita cómo se solicita PostgreSQL. Deben leerse en conjunto y no prueban por sí solas el parche exacto del servidor.

## Resultados observados

- H2: el XML de Surefire para <code>TransactionRepositoryH2Test</code> registra 8 pruebas, 0 fallos, 0 errores y 0 omitidas. La captura 08 no se usa como evidencia concluyente del motor debido a la discrepancia del comando visible.
- Docker: `docker info` terminó correctamente; Docker Desktop Server 29.6.1 estaba disponible.
- PostgreSQL: el XML de Failsafe para `TransactionRepositoryPostgresIT` registra 8 pruebas, 0 fallos, 0 errores y 0 omitidas. La etiqueta configurada es `postgres:16-alpine`; el XML no registra el parche exacto del servidor utilizado.
- Validación completa: los cinco XML de Surefire/Failsafe registran 33 pruebas, 0 fallos, 0 errores y 0 omitidas: 16 del Ejercicio A, 8 de H2, 1 de contexto Spring y 8 de PostgreSQL.

Los XML locales se generan en `target/surefire-reports/` y `target/failsafe-reports/`; `target/` está excluida de Git. Los reportes deben regenerarse al ejecutar las pruebas en otro equipo; no forman parte de estas capturas versionadas.

Las ejecuciones mostraron avisos no bloqueantes por metadatos Maven con certificado no confiable y por dos copias de `org.json.JSONObject` en el classpath. No cambié dependencias ni configuraciones para ocultarlos; las pruebas terminaron correctamente.
