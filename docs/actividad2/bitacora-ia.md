# Bitácora de IA - Actividad 2

## Configuración del entorno de pruebas

**Fecha:** 14 de diciembre de 2026.

**Objetivo:** configurar las herramientas de automatización aprobadas sin modificar el código funcional ni generar pruebas adicionales de negocio.

### Cambios realizados

- Se añadió al backend `spring-boot-starter-test` con JUnit Jupiter y Mockito gestionados por Spring Boot 4.0.10.
- Se retiró el override de JUnit 5.13.4 y se conserva JUnit Jupiter 6.0.3 administrado por Spring Boot 4.0.10.
- Se añadió JaCoCo Maven Plugin 0.8.16 en la fase `verify`.
- Se conservó H2 2.4.240 como base independiente disponible para pruebas.
- Se creó `backend/src/main/resources/application-test.properties` con H2 en memoria y puerto 8081.
- Se añadió la variante test de `backend/src/test/resources/application-test.properties` para cargar datos ficticios en suites Spring.
- Se creó `backend/src/test/resources/test-data.sql` con tres salas sintéticas exclusivas del perfil `test`.
- Se añadieron Vitest 5.1.2, React Testing Library 16.3.3 y Playwright Test 1.66.0 al frontend.
- Se creó la configuración Playwright con contextos nuevos y pruebas en puertos `5174`/`8081`.
- Se creó un caso inicial de configuración E2E sin datos persistentes ni almacenamiento de sesión.
- Se añadieron scripts Windows `.cmd` y `.ps1` para instalar y ejecutar el entorno.

### Archivos creados o modificados

1. `backend/pom.xml`
2. `backend/src/main/resources/application-test.properties`
3. `backend/src/test/resources/application-test.properties`
4. `backend/src/test/resources/test-data.sql`
5. `frontend/package.json`
6. `frontend/package-lock.json`
7. `frontend/vite.config.js`
8. `frontend/playwright.config.js`
9. `frontend/tests/e2e/configuracion.spec.js`
10. `frontend/scripts/start-backend-test.ps1`
11. `scripts/pruebas-instalar.ps1`
12. `scripts/pruebas-instalar.cmd`
13. `scripts/pruebas-ejecutar.ps1`
14. `scripts/pruebas-ejecutar.cmd`

### Comandos documentados

Instalación desde la raíz de Windows:

```powershell
.\scripts\pruebas-instalar.cmd
```

Equivalente directo:

```powershell
.\scripts\pruebas-instalar.ps1
```

Ejecución completa desde la raíz:

```powershell
.\scripts\pruebas-ejecutar.cmd
```

Equivalente directo:

```powershell
.\scripts\pruebas-ejecutar.ps1
```

Comandos individuales:

```powershell
Set-Location backend
.\mvnw.cmd -B -ntp clean verify
```

```powershell
Set-Location frontend
npm.cmd ci
npm.cmd run test:unit
npx.cmd playwright install chromium
npm.cmd run test:e2e
npm.cmd run build
```

### Aislamiento de datos

- El perfil `test` usa `jdbc:h2:mem:reservasmart-test`; no apunta a `data/reservasmart.mv.db`.
- El backend de pruebas escucha únicamente en `127.0.0.1:8081`.
- El frontend de pruebas escucha en `127.0.0.1:5174` y redirige `/api` al backend de prueba mediante `VITE_API_TARGET`.
- Playwright usa contextos browser no persistentes, resultados locales bajo `test-results/` y artefactos bajo rutas ignoradas por Git.
- Los datos sintéticos no contienen información personal ni credenciales reales.

### Verificaciones ejecutadas

- Maven confirmó JUnit Jupiter 6.0.3, JUnit Platform 6.0.3, Mockito 5.20.0 y H2 2.4.240.
- Maven `clean verify` confirmó el empaquetado y la preparación JaCoCo; no había pruebas ejecutables durante esta configuración.
- El backend arrancó con el perfil `test` en `127.0.0.1:8081` y reportó `jdbc:h2:mem:reservasmart-test`.
- `GET http://127.0.0.1:8081/api/salas` respondió datos sintéticos de la migración demo.
- `npm ci` instaló las dependencias frontend y Playwright reportó 65 paquetes auditados sin vulnerabilidades.
- La descarga inicial de Chromium fue interrumpida por el servidor de descargas y quedó pendiente de reintento.

### Pendientes

- Completar la descarga de Chromium y ejecutar Playwright con la navegación real.
- Implementar las pruebas funcionales de los RF una vez aprobada la fase correspondiente.
- Alcanzar y comprobar la meta JaCoCo de al menos 80 % de líneas.
- Registrar cobertura y resultados reales en la matriz de trazabilidad.

## Pruebas unitarias JUnit Jupiter y Mockito

**Fecha:** 14 de diciembre de 2026.

**Archivos creados:**

- `backend/src/test/java/com/reservasmart/service/HorarioTest.java`
- `backend/src/test/java/com/reservasmart/service/SalaServiceTest.java`
- `backend/src/test/java/com/reservasmart/service/ReservaServiceTest.java`
- `backend/src/test/java/com/reservasmart/dto/ValidacionDtoTest.java`

Las pruebas cubren gestión de salas, nombre y capacidad, límites horarios, disponibilidad, registro, cancelación, sala inactiva, franja ocupada y datos inválidos. Los relojes se fijaron con `Clock.fixed` y no dependen del día real. Las clases externas se aislaron con mocks de repositorios y `SalaService`.

**Ejecución inicial:** se detectaron cuatro errores de prueba: un matcher Mockito usado sobre un argumento entero primitivo y un stub innecesario. Se corrigieron los stubs/matchers, sin modificar el código funcional ni las expectativas de negocio.

**Ejecución final observada:**

```text
Tests run: 27, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Se ejecutó además `clean verify` con las cuatro clases seleccionadas y se generó JaCoCo. El primer informe unitario respondió 55 % de líneas sobre 224 líneas analizadas (122 cubiertas y 102 no cubiertas).

## Pruebas de integración Spring Boot

**Fecha:** 14 de diciembre de 2026.

**Archivos creados:**

- `backend/src/test/java/com/reservasmart/integration/RelojIntegracionConfig.java`
- `backend/src/test/java/com/reservasmart/integration/SalaIntegracionTest.java`
- `backend/src/test/java/com/reservasmart/integration/ReservaIntegracionTest.java`
- `backend/src/test/java/com/reservasmart/integration/PersistenciaIntegracionTest.java`

Las pruebas usan `@SpringBootTest`, MockMvc y repositorios JPA reales sobre H2. El perfil `test` usa H2 en memoria y la prueba de reinicio usa un archivo temporal creado bajo el directorio temporal de Windows. No se accedió a `data/reservasmart.mv.db`.

Se verificaron creación/edición de salas, validaciones, disponibilidad, reservas, duplicados, cancelación/liberación, filtros, indicadores, concurrencia y persistencia después de reiniciar.

**Hallazgo de compatibilidad:** fijar JUnit Jupiter 5.13.4 produjo `NoSuchMethodError` con Spring Framework 7/Spring Test 7. Se retiró el override y se usó JUnit Jupiter 6.0.3 administrado por Spring Boot 4.0.10.

**Hallazgo funcional:** el modelo actual no declara unicidad de nombres de sala. La integración confirmó que dos salas con el mismo nombre reciben 201 y pueden coexistir. Esto no incumple los RF actuales, que exigen nombre no vacío pero no nombre único.

**Resultado observado:**

```text
SalaIntegracionTest: 4 pruebas, 0 fallos, 0 errores
ReservaIntegracionTest: 8 pruebas, 0 fallos, 0 errores
PersistenciaIntegracionTest: 1 prueba, 0 fallos, 0 errores
Suite backend completa: 40 pruebas, 0 fallos, 0 errores
BUILD SUCCESS
```

JaCoCo reportó 190 líneas cubiertas de 224 (84,82 %), superando RNF-05. El informe HTML está en `backend/target/site/jacoco/index.html` y los reportes Surefire en `backend/target/surefire-reports/`.

## Pruebas end-to-end con Playwright

**Fecha:** 14 de diciembre de 2026.

**Archivos creados o modificados:**

- `frontend/playwright.config.js`
- `frontend/tests/e2e/helpers.js`
- `frontend/tests/e2e/navegacion.spec.js`
- `frontend/tests/e2e/salas.spec.js`
- `frontend/tests/e2e/reservas.spec.js`
- `frontend/package.json`
- `README.md`

Playwright se configuró con base URL `127.0.0.1:5174`, backend aislado `127.0.0.1:8081`, H2 en memoria, reporter HTML, capturas ante fallos y trazas conservadas ante fallos. Se ejecutaron proyectos desktop y mobile con 1280 y 360 px.

**Correcciones observadas:**

- Se corrigió la ruta del script que inicia el backend de prueba.
- Se desactivó video porque requería FFmpeg externo no disponible.
- Se configuró Chrome local como ejecutable del navegador.
- Los selectores se ajustaron a nombres reales: “Crear sala”, celdas exactas y filas por nombre.
- Se añadió un filtro por capacidad dentro de la fila creada para evitar coincidencias con otras salas.

**Ejecución final observada:**

```text
desktop: 4 pruebas aprobadas
mobile: 4 pruebas aprobadas
8 pruebas aprobadas, 0 fallos
BUILD SUCCESS
```

Los escenarios cubrieron navegación, validaciones de sala, disponibilidad, alta confirmada, conflicto HTTP 409 contra la misma franja, cancelación y reutilización.

**Comandos verificados:**

```powershell
Set-Location frontend
npm.cmd run test:e2e -- --project=desktop
npm.cmd run test:e2e -- --project=mobile
npm.cmd run test:e2e
npm.cmd run test:e2e:report
```

El reporte HTML quedó en `frontend/playwright-report/`. Las capturas y trazas de una ejecución fallida anterior quedaron como evidencia en `frontend/test-results/`; no contienen datos personales.

## Consolidación final del entorno completo

**Fecha:** 14 de diciembre de 2026.

Se volvió a ejecutar el backend con `clean verify`: 40 pruebas backend aprobadas, 0 fallos y 0 errores. JaCoCo informó 190 líneas cubiertas de 224, equivalente a 84,82 % y cumplimiento de RNF-05.

Se volvió a ejecutar Playwright completo: 8 pruebas aprobadas, 4 a 1280 px y 4 a 360 px.

Se ejecutó Vitest con el comando configurado. Al no existir archivos `src/**/*.test.js` o `src/**/*.test.jsx`, Vitest terminó con código 0 y informó `No test files found`. Se clasificó como omitido/no ejecutado, no como aprobado.

Se detectó y corrigió que Vitest podía descubrir las pruebas Playwright. La configuración Vite ahora limita Vitest a `src/**/*.test.*` y excluye `tests/e2e/**`.

Se creó [docs/actividad2/resultados-pruebas.md](resultados-pruebas.md) con resumen, matriz de identificadores, requisito asociado, resultados esperados/obtenidos, estados, evidencia, correcciones y cobertura real.
