# Registro de incidencias y resoluciones

Este documento registra los problemas encontrados durante la implementación y validación de PaymentTest Lab. Distingue los errores que impidieron una ejecución, los problemas de presentación de evidencias, las advertencias no bloqueantes y las limitaciones conocidas. Los resultados finales se documentan en el README y en el plan de pruebas.

## 1. Incompatibilidad de bytecode entre Java 21 y Java 17

**Síntoma:** Surefire no pudo descubrir las pruebas de `PaymentGatewayClientPactTest` y terminó con cero pruebas ejecutadas. El dump de Surefire registró:

```text
UnsupportedClassVersionError:
PaymentGatewayClient has been compiled by a more recent version
of the Java Runtime (class file version 65.0),
this version only recognizes class file versions up to 61.0
```

**Diagnóstico:** el archivo compilado `PaymentGatewayClient.class` tenía major version 65 (Java 21), mientras que el proceso Maven ejecutaba Java 17 y solo reconocía major version 61. No se pudo determinar qué herramienta o configuración produjo el bytecode incompatible. La evidencia apuntó a un artefacto de compilación que no correspondía al runtime; no a un defecto de JUnit, Pact o la lógica del cliente.

**Resolución:**

1. Se comprobó que `java -version`, `javac -version` y `mvn -version` utilizaban JDK 17.0.20.1.
2. Se ejecutó `mvn clean` para eliminar los artefactos anteriores de `target/`.
3. Se recompiló y ejecutó `mvn "-Dtest=PaymentGatewayClientPactTest" test`.
4. La prueba terminó con BUILD SUCCESS: 1 ejecutada, 0 fallos, 0 errores y 0 omitidas. El nuevo `PaymentGatewayClient.class` quedó en major version 61.

**Impacto:** no fue necesario modificar código fuente, pruebas, dependencias ni el POM. La corrección consistió en alinear el entorno y regenerar los artefactos con Java 17.

## 2. Argumento de Failsafe en PowerShell

**Síntoma:** la invocación de Maven con `-Dit.test=TransactionRepositoryPostgresIT` sin comillas no entregó la propiedad como se esperaba al ejecutar desde PowerShell.

**Resolución:** se pasó el argumento completo entre comillas:

```powershell
mvn "-Dit.test=TransactionRepositoryPostgresIT" verify
```

La ejecución corregida terminó en BUILD SUCCESS y registró 8 pruebas Failsafe aprobadas, sin fallos, errores ni omisiones. La forma entre comillas quedó incorporada a los comandos de documentación para evitar repetir el problema.

## 3. Revisión y corrección de capturas del Ejercicio C

La auditoría visual encontró dos problemas de correspondencia entre nombre y contenido:

- La primera versión de `11-pact-consumer.png` mostraba una ejecución de PostgreSQL del Ejercicio B, no la prueba Pact Consumer. Se sustituyó por la captura de `PaymentGatewayClientPactTest`, con 1 prueba aprobada, 0 fallos, 0 errores y BUILD SUCCESS.
- La primera versión de `15-validacion-integral.png` era una copia exacta de `14-pruebas-wiremock.png`; por tanto, no demostraba `mvn clean verify`. Se sustituyó por una captura de la ejecución integral que muestra el comando, las 8 pruebas Failsafe aprobadas y BUILD SUCCESS.

Después de la corrección se compararon los hashes SHA-256 de las capturas 14 y 15: son distintos. La captura 15 muestra el resumen Failsafe, no el total completo de Surefire; el total de 36 pruebas se sustenta en los reportes XML de la ejecución local y se registra en el README. No se atribuye a esa imagen información que no aparece en ella.

## 4. Advertencias de Maven que no bloquearon la validación

Durante distintas ejecuciones se observaron estas advertencias:

- **Metadatos Maven / certificado PKIX:** Maven no pudo descargar metadatos de prefijos desde el repositorio de snapshots de jvnet porque la cadena de certificados no fue reconocida (`certificate_unknown`). La advertencia no impidió que las dependencias y plugins necesarios para las ejecuciones se resolvieran ni que las pruebas terminaran correctamente.
- **Clases duplicadas de `org.json.JSONObject`:** se informó de dos copias en el classpath. No se observó un fallo asociado en las pruebas registradas.
- **Integración opcional Arcmutate-Spring de PIT:** PIT mostró un aviso relacionado con la integración opcional de Spring. El informe PIT se generó y registró 11/11 mutantes eliminados.

No se cambiaron dependencias ni versiones para ocultar estas advertencias. Los comandos de validación terminaron con BUILD SUCCESS. Si se reutiliza el proyecto en otro entorno, conviene revisar la configuración de certificados y el classpath si las advertencias se convierten en errores.

## 5. Límites de las evidencias y del alcance

- **Mockito:** el código de `CommissionServiceTest` sí contiene verificaciones `verify`, `verifyNoMoreInteractions` y `verifyNoInteractions`. La captura 02 muestra `@Mock`, la inyección en el servicio real y las pruebas aprobadas, pero no deja visibles esas llamadas. Por eso la documentación no afirma que la imagen muestre verificaciones que no aparecen en ella.
- **Versión exacta de PostgreSQL:** Testcontainers está configurado con `postgres:16-alpine`. Los XML de pruebas confirman los resultados, pero no registran el parche exacto del servidor. No se afirma que esos XML demuestren PostgreSQL 16.15.
- **Verificación Pact del proveedor:** el contrato incluye aprobación HTTP 200 y rechazo HTTP 422, y se describe cómo un proveedor podría cargarlo, preparar sus estados y ejecutar un verificador contra su endpoint. El repositorio no contiene proveedor ni endpoint real; esa verificación no se ejecutó.
- **Reportes Maven:** `target/` está excluida de Git. Los XML Surefire/Failsafe se generan al ejecutar Maven localmente; las capturas y el informe PIT versionado permiten revisar las evidencias incluidas, pero no se debe presentar un XML local ignorado como si estuviera publicado en el repositorio.

### Discrepancia de la captura 08 del Ejercicio B

La inspección directa del PNG actual de <code>evidencias/ejercicio-b/08-pruebas-h2.png</code> muestra en la terminal el comando <code>TransactionRepositoryH2Test</code>, SQL de Hibernate y ocho pruebas con ese nombre. La pestaña activa del editor, en cambio, conserva abierta la captura 05 de A; ese contexto mixto se deja señalado, y los XML de Surefire/Failsafe siguen siendo la fuente verificable para separar los resultados por motor. La imagen 09 muestra `TransactionRepositoryPostgresIT` y Failsafe; la captura 10 muestra la configuración con Testcontainers. Ninguna captura de ejecución identifica la versión exacta del motor.
## 6. Estado final registrado

- `mvn clean verify`: 36 pruebas (28 Surefire y 8 Failsafe), 0 fallos, 0 errores y 0 omitidas.
- Ejercicio C: 3 pruebas (1 Pact Consumer y 2 WireMock), aprobadas.
- Ejercicio B: 8 escenarios compartidos, aprobados en H2 y en PostgreSQL/Testcontainers.
- Ejercicio A: 16 pruebas del ejercicio; PIT eliminó 11/11 mutantes, sin supervivientes ni mutantes sin cobertura, y reportó 20/20 líneas cubiertas.
- `mvn clean verify pitest:mutationCoverage`: ejecución integral y análisis PIT registrados como BUILD SUCCESS.
- El proveedor Pact real no está implementado ni verificado; esta limitación está declarada en la documentación.
