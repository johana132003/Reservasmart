# Plan de pruebas - Actividad 2

## 1. Información base

- Proyecto: ReservaSmart.
- Alcance analizado: Spring Boot, React, H2/Flyway, API REST y interfaz local.
- Versiones reales observadas: Java 25.0.2, Maven Wrapper 3.3.4/Maven 3.9.16, Spring Boot 4.0.10, Springdoc 3.0.3, H2 2.4.240, Flyway 11.14.1, Node.js 24.15.0, npm 11.12.1, React 19.3.1, React Router 8.5.4, Vite 8.4.3 y Bootstrap 5.3.9.
- Fecha del análisis: 14 de diciembre de 2026.
- Estado: planificación; no se han creado ni ejecutado pruebas automatizadas.

Fuentes funcionales y técnicas: [requisitos](../requisitos.md), [arquitectura](../arquitectura.md), [entorno](../entorno-desarrollo.md), [matriz de trazabilidad](../matriz-trazabilidad.md) y [bitácora](../bitacora-ia.md).

## 2. Objetivos

1. Verificar que las 8 funcionalidades RF-01 a RF-08 cumplen sus criterios de aceptación.
2. Comprobar las 10 franjas de 08:00 a 17:00, los límites exactos del reloj y la zona horaria `America/Bogota`.
3. Validar que una sala no pueda tener dos reservas confirmadas simultáneas para la misma fecha e inicio.
4. Comprobar cancelaciones idempotentes, liberación de franjas y conservación del historial.
5. Verificar los indicadores del dashboard, su orden y el límite de cinco próximas reservas.
6. Demostrar persistencia de salas, reservas, estados e identificadores al reiniciar H2 en archivo.
7. Validar los contratos HTTP, los errores seguros, la interfaz responsiva y los mensajes en español.
8. Alcanzar al menos 80 % de líneas backend según un informe agregado de JaCoCo.

## 3. Alcance y exclusiones

### Incluido

- Gestión de salas: alta, lectura, listado, edición y desactivación lógica.
- Disponibilidad: fecha, hora opcional, sala activa/inactiva y cálculo de franjas libres.
- Reservas: creación, consulta individual, historial, filtros y cancelación.
- Dashboard: salas activas, confirmadas/canceladas de hoy y próximas confirmadas.
- Persistencia H2, migraciones Flyway y restricción única de franjas confirmadas.
- Concurrencia sobre operaciones contra H2 real y bloqueo de filas por sala.
- Validación de DTO, parámetros, JSON, estados HTTP y errores en español.
- Cuatro vistas React, navegación, modales, estados de carga/error y adaptabilidad a 360 y 1280 px.
- Rendimiento local con 10 salas y 1 000 reservas sintéticas.
- Construcción, instalación reproducible y arranque limpio.

### Excluido

- Autenticación, autorización, pagos y servicios externos.
- Despliegue público, CI/CD, HTTPS y pruebas de carga distribuida.
- Compatibilidad con navegadores distintos de Chromium en esta fase.
- Migración a motores de datos distintos de H2.

## 4. Funcionalidades priorizadas

| Prioridad | ID | Riesgo principal | Validación principal |
| --- | --- | --- | --- |
| P0 | RF-03/RF-04 | Dos confirmaciones idénticas o solapamiento | Restricción única, transacciones y carreras simultáneas |
| P0 | RF-01 | Baja permitida con reserva futura o edición que pierda estado | Bloqueo pesimista y confirmadas vigentes |
| P0 | RF-02 | Franjas calculadas con hora pasada o fecha incorrecta | Reloj fijo en Bogotá y frontera exacta |
| P0 | RF-06 | Cancelación fuera de plazo o pérdida de reutilización | Fecha/hora, estado, nulos calculados e idempotencia |
| P0 | RF-08 | Datos o IDs perdidos al reiniciar | Archivo H2 temporal y recarga tras reinicio |
| P1 | RF-05 | Filtros omitidos/mezclados o orden incorrecto | Combinaciones y orden ascendente |
| P1 | RF-07 | Indicadores/cupo próximo inconsistentes | Cambio de día, ceros y más de cinco |
| P1 | RNF-01/RNF-02 | Interfaz corta o consumo REST fuera del contrato | E2E, ancho 360/1280 y consola |
| P2 | RNF-03/RNF-04/RNF-05/RNF-06 | Errores, lentitud, cobertura o build no reproducible | Seguridad de errores, medición, JaCoCo y copia limpia |

## 5. Estrategia de pruebas

### 5.1 Pirámide propuesta

1. **Unitarias backend:** reglas puras y servicios con reloj controlado, mocks de repositorios y casos de DTO. Herramienta base JUnit Jupiter gestionada por Spring Boot; Mockito será el framework de dobles incluido por la línea Spring Boot.
2. **Integración backend:** `@SpringBootTest` con H2 real, Flyway, repositorios JPA, controladores y transacciones. MockMvc valida códigos HTTP y JSON sin modificar el servidor real.
3. **Concurrencia:** pruebas con dos transacciones independientes y una barrera de sincronización. Se ejecutarán pares alta/al alta, alta/desactivación y desactivación/edición sobre H2 real.
4. **Persistencia:** esquema nuevo, migraciones y reinicio sobre una base temporal independiente. Comparar IDs, estados, disponibilidad y datos conservados.
5. **Frontend unitario:** Vite, Vitest y React Testing Library para utilidades de fecha, cliente HTTP, estados de carga/error y componentes aislados.
6. **E2E navegador:** Playwright Test con Chromium contra backend y frontend reales. Debe limpiar o aislar datos antes y después de cada flujo.
7. **Rendimiento:** medición HTTP completa contra 10 salas y 1 000 reservas sintéticas, con 5 solicitudes de calentamiento y 30 mediciones consecutivas por operación. Registrar máximo y entorno.
8. **Cobertura:** JaCoCo agregado sobre las clases backend del build, excluyendo únicamente configuración que no represente lógica si se aprueba explícitamente.

### 5.2 Datos y reloj

- Usar nombres, fechas e identificadores sintéticos; no usar datos personales.
- Controlar `Clock` en pruebas y fijar ejemplos en la zona `America/Bogota`.
- Casos de referencia: hoy a las 10:00:00, 10:00:01, 11:00:00, 17:00:00 y 17:00:01.
- Franjas válidas: 08:00 a 17:00; fin excluido del intervalo y duración fija de una hora.
- Base aislada por prueba. Para reinicio, usar un archivo temporal distinto del archivo local ignorado por Git.

### 5.3 Entorno de pruebas

- Backend: JDK 25.0.2, Maven Wrapper 3.3.4, Maven 3.9.16 y Puerto 8080.
- Frontend: Node 24.15.0, npm 11.12.1, Vite 8.4.3 y Puerto 5173.
- Navegador: Chromium instalado por Playwright 1.66.0 en Windows 11.
- Dependencias a incorporar solo después de aprobar la fase de implementación: `spring-boot-starter-test` para JUnit/Mockito/MockMvc, JaCoCo 0.8.16, Vitest 5.1.2, React Testing Library 16.3.3 y `@playwright/test` 1.66.0.

Estas herramientas son compatibles con las versiones reales documentadas. Las instalaciones futuras deben volver a consultar el registro oficial y la matriz de compatibilidad de Spring antes de fijarse.

### 5.4 Criterios de entrada y salida

**Entrada:** backend y frontend compilados, H2/Flyway disponibles, puerto 8080/5173 libres y datos de prueba aislados.

**Salida:** ninguna prueba fallida crítica; resultados observados registrados; ningún dato real o secreto incluido; cobertura backend ≥ 80 % de líneas; cuatro vistas verificadas a 360 y 1280 px; RNF-04 ≤ 2 s por operación medida.

## 6. Matriz de casos

Convención: P = positivo, N = negativo, L = límite.

| ID | RF/RNF | Tipo | Precondición/datos | Pasos o comprobación | Resultado esperado |
| --- | --- | --- | --- | --- | --- |
| PT-SAL-01 | RF-01 | P | Catálogo vacío | POST sala con nombre válido y capacidad 1 | 201; `activa=true`; ID positivo |
| PT-SAL-02 | RF-01 | L | Capacidad 2147483647 | Crear sala | 201; se conserva el máximo aceptado |
| PT-SAL-03 | RF-01 | N | Nombre vacío, solo espacios o `null` | Crear sala | 400/VALIDACION; sin cambio |
| PT-SAL-04 | RF-01 | L/N | Capacidad 0, negativa, fraccionaria o superior a 2147483647 | Crear/editar | 400/VALIDACION; sin cambio |
| PT-SAL-05 | RF-01 | P | Sala activa | PATCH nombre/capacidad con al menos un campo | 200; los demás campos conservados |
| PT-SAL-06 | RF-01 | N | PATCH con cuerpo vacío, solo `null` o ambos campos omitidos | Editar | 400/VALIDACION; sin cambio |
| PT-SAL-07 | RF-01 | P | Confirmada futura o hoy posterior a ahora | Desactivar | 409/SALA_CON_RESERVAS |
| PT-SAL-08 | RF-01 | P | Solo confirmadas iniciadas/canceladas | Desactivar | 200/activa=false; historial retenido |
| PT-SAL-09 | RF-01 | N | ID inexistente o 0/negativo | GET/PATCH | 404 o 400 según contrato |

| PT-DIS-01 | RF-02 | P | Sala activa; hoy 10:00:00 | Consultar sin hora | Incluir 10:00 y todas las posteriores hasta 17:00 |
| PT-DIS-02 | RF-02 | L | Hoy 10:00:01 | Consultar sin hora | Primer inicio 11:00; no redondear 10:00 |
| PT-DIS-03 | RF-02 | L | Hoy 17:00:01 | Consultar sin hora | 200 con cero franjas |
| PT-DIS-04 | RF-02 | L/P | Hoy 08:00:00 | Consultar inicio 08:00 | 200; franja disponible si no ocupada |
| PT-DIS-05 | RF-02 | L/N | Hoy 08:00:01 | Consultar inicio 08:00 explícito | 400/FRANJA_PASADA |
| PT-DIS-06 | RF-02 | N | Inicios 07:00, 08:30, 18:00 o formato inválido | Consultar/crear | 400/INICIO_INVALIDO |
| PT-DIS-07 | RF-02 | N | Fecha anterior a hoy | Consultar | 400/FECHA_PASADA |
| PT-DIS-08 | RF-02 | P | Sala inactiva | Consultar día futuro | 200; todas las franjas no disponibles |
| PT-DIS-09 | RF-02 | P | Franja confirmada | Consultar | 200; franja ocupada |

| PT-RES-01 | RF-03 | P | Sala activa y 08:00 libre futura | POST reserva | 201/CONFIRMADA; fin 09:00 e ID propio |
| PT-RES-02 | RF-03 | L/P | Último inicio 17:00 libre en fecha futura | POST reserva | 201/CONFIRMADA; fin 18:00 |
| PT-RES-03 | RF-03 | N | Sala inactiva | POST reserva | 409/SALA_INACTIVA; sin cambios |
| PT-RES-04 | RF-03 | N | Franja ocupada | POST reserva | 409/FRANJA_OCUPADA |
| PT-RES-05 | RF-03 | N | Fecha/hora pasadas o campos faltantes/tipos inválidos | POST reserva | 400 seguro; sin cambios |
| PT-RES-06 | RF-04 | P | Dos franjas contiguas 10:00 y 11:00 | Crear ambas | 201 y 201 |
| PT-RES-07 | RF-04 | P | Dos salas distintas a la misma hora | Crear ambas | 201 y 201 |
| PT-RES-08 | RF-04 | P | Dos altas idénticas concurrentes | Barrera y transacciones reales | Un 201, un 409 y una sola confirmada |
| PT-RES-09 | RF-04 | P | Restricción única directa en H2 | Insertar confirmada duplicada | SQL/constraint violation mapeada a 409 |

| PT-HIS-01 | RF-05 | P | Historial mixto | GET sin filtros | 200; orden fecha, hora e ID ascendentes |
| PT-HIS-02 | RF-05 | P | Filtro por sala/fecha/estado aislados | GET combinación por separado | Solo coincidencias |
| PT-HIS-03 | RF-05 | P | Tres filtros combinados | GET | Solo intersección esperada |
| PT-HIS-04 | RF-05 | P | Sin coincidencias | GET filtros válidos | 200 con lista vacía |
| PT-HIS-05 | RF-05 | P | ID existente | GET por ID | 200 con datos completos |
| PT-HIS-06 | RF-05 | N | ID inexistente/0/negativo o estado inválido | GET | 404 o 400 según contrato |

| PT-CAN-01 | RF-06 | P | Confirmada futura | Cancelar una vez | 200/CANCELADA; franja libre |
| PT-CAN-02 | RF-06 | P | Reserva ya cancelada | Repetir cancelación | 200; mismo estado sin cambios |
| PT-CAN-03 | RF-06 | P | Cancelada y franja libre | Crear nueva reserva | 201 con ID distinto |
| PT-CAN-04 | RF-06 | L/N | Cancelar exactamente al inicio | PATCH | 409/RESERVA_INICIADA |
| PT-CAN-05 | RF-06 | N | Cancelar después del inicio | PATCH | 409/RESERVA_INICIADA |
| PT-CAN-06 | RF-06 | N | Cancelar ID inexistente | PATCH | 404/RESERVA_NO_ENCONTRADA |

| PT-DAS-01 | RF-07 | P | Hoy sin reservas y todas las salas inactivas | Consultar dashboard | Ceros y lista vacía |
| PT-DAS-02 | RF-07 | P | Confirmadas/canceladas hoy por separado | Consultar dashboard | Totales individuales correctos |
| PT-DAS-03 | RF-07 | P | Más de cinco próximas confirmadas | Consultar dashboard | Máximo cinco, orden fecha/hora/ID |
| PT-DAS-04 | RF-07 | L | Reserva futura a las 08:00 y una confirmada iniciada | Consultar a un instante | La iniciada no se incluye como próxima |
| PT-DAS-05 | RF-07 | P | Cancelación y alta posterior | Actualizar dashboard | Contadores y próximas reflejan el estado |

| PT-PER-01 | RF-08 | P | Datos modificados y cancelados | Reiniciar mismo archivo temporal | IDs, estados y salas coinciden |
| PT-PER-02 | RF-08 | P | Reinicio con reloj distinto | Consultar disponibilidad/historial | El historial persiste y disponibilidad usa reloj actual |
| PT-PER-03 | RT-01 | P | Base vacía; arranque | Flyway y segundo arranque | Migraciones aplicadas una vez; datos conservados |
| PT-DBU-01 | PF-04 | P | Alta concurrente y desactivación | Barrera y bloqueo por sala | Alta 201 o 409; desactivación no deja confirmada futura |

| PN-ERR-01 | RNF-03 | N | JSON mal formado, propiedad desconocida, número como objeto/float, fecha inválida | Enviar solicitudes | 400; cuerpo español seguro; sin cambios parciales |
| PN-ERR-02 | RNF-03 | N | Recurso inexistente y método no permitido | Solicitar | 404/405 sin detalles internos |
| PN-ERR-03 | RNF-03 | N | Fallo inesperado inducido | Inyectar excepción controlada | 500/ERROR_INTERNO; sin trazas ni detalles |
| PN-E2E-01 | RNF-01/RNF-02 | P | Navegador en 360 px | Ejecutar 4 vistas y navegación móvil | Sin recorte ni desplazamiento horizontal |
| PN-E2E-02 | RNF-01/RNF-02 | P | Navegador en 1280 px | Ejecutar CRUD, disponibilidad y cancelación | Flujos completos y API única como fuente |
| PN-E2E-03 | RNF-01 | N | API caída | Abrir/cambiar vistas | Mensaje seguro y opción Reintentar |
| PN-PER-01 | RNF-04 | P | 10 salas/1000 reservas; 5 calentamientos | 30 mediciones HTTP por salas, reservas, disponibilidad y dashboard | Máximo de cada operación ≤ 2000 ms |
| PN-COV-01 | RNF-05 | P | Suite backend completa | Generar informe agregado JaCoCo | ≥ 80 % de líneas |
| PN-BUILD-01 | RNF-06 | P | Copia limpia sin `data/`, target ni node_modules | `npm ci`, migraciones y arranque | Build/reinicio reproducibles |

## 7. Herramientas compatibles y configuración futura

| Capa | Herramienta | Versión propuesta | Uso |
| --- | --- | --- | --- |
| Backend unitario/integración | JUnit Jupiter y Spring Test | JUnit 6.0.3 gestionado por Boot 4.0.10 | Servicios, controladores, MockMvc y reloj fijo |
| Backend dobles | Mockito | 5.20.0 gestionado por Boot 4.0.10 | Mocks unitarios y aislados |
| Cobertura backend | JaCoCo Maven Plugin | 0.8.16 | Informe agregado de líneas |
| Persistencia/concurrencia | H2/Flyway existentes | H2 2.4.240, Flyway 11.14.1 | Base real temporal y restricciones |
| Frontend unitario | Vitest + Vite | Vitest 5.1.2, Vite 8.4.3 | Componentes, utilidades y cliente API |
| React DOM | React Testing Library | 16.3.3 | Render y accesibilidad básica |
| E2E | Playwright Test | 1.66.0 | Cuatro vistas y responsive en Chromium |
| Construcción backend | Maven Wrapper | 3.3.4 | Wrapper; Maven 3.9.16 |

No se modificarán el POM ni `package.json` hasta la fase siguiente aprobada. Antes de fijar cualquier dependencia se volverá a comprobar compatibilidad oficial.

## 8. Riesgos y mitigaciones

| Riesgo | Probabilidad/impacto | Mitigación |
| --- | --- | --- |
| Carrera entre disponibilidad y alta | Alta/alto | Reloj fijo, bloqueo por sala y restricción única |
| Zonas horarias mal calculadas | Media/alto | Comparar siempre con Bogotá y datos locales sin desplazamiento |
| Prueba de concurrencia falsa por serialización excesiva | Media/medio | Barreras, H2 real y dos transacciones independientes |
| Datos locales contaminados | Media/alto | Archivos temporales fuera de Git y limpieza entre pruebas |
| Errores HTTP distintos por validación | Media/medio | Contratos MockMvc y assertions del cuerpo/código |
| Prueba E2E dependiente de reloj real | Alta/medio | Congelar reloj del navegador donde sea posible |
| Suite demasiado lenta o frágil | Media/medio | Datos pequeños, selectores semánticos y timeouts acotados |
| Cobertura medida sin integración | Media/alto | JaCoCo agregado y suite backend completa |
| Dependencias incompatibles con Boot 4 | Media/alto | Usar BOM y no mezclar starters de líneas distintas |

## 9. Evidencia y trazabilidad

Cada suite futura deberá registrar:

- Comando ejecutado y entorno.
- Caso y ID de trazabilidad.
- Resultado observado sin ocultar defectos.
- Captura o reporte Playwright solo para evidencia visual.
- Informe JaCoCo y máximo de latencia cuando aplique.
- Archivos modificados y incidencias encontradas.

La matriz existente debe enlazar cada nuevo caso a RF/RNF/RT y mantener como pendientes los casos no ejecutados. No se considerará completa una prueba hasta observar su resultado.

## 10. Estado ejecutado de pruebas de integración

El 14 de diciembre de 2026 se ejecutaron las pruebas de integración Spring Boot sobre H2 aislado.

- 13 pruebas de integración: 0 fallos y 0 errores.
- 27 pruebas unitarias: 0 fallos y 0 errores.
- Suite backend completa: 40 pruebas, 0 fallos y 0 errores.
- Persistencia reiniciada mediante un archivo H2 temporal creado fuera de `data/`.
- Concurrencia comprobada mediante dos solicitudes HTTP independientes a una misma franja.
- Cobertura agregada JaCoCo: 84,82 % de líneas, cumpliendo RNF-05.
- Informe HTML: `backend/target/site/jacoco/index.html`.
- Reportes Surefire: `backend/target/surefire-reports/`.

La versión JUnit administrada por Spring Boot 4.0.10 es JUnit Jupiter 6.0.3. Se descartó fijar JUnit 5.13.4 porque Spring Framework 7/Spring Test 7 exige la API JUnit 6 y produjo `NoSuchMethodError`. Las pruebas usan JUnit Jupiter y conservan la sintaxis Arrange, Act y Assert.

El contrato y el esquema actuales no definen que el nombre de sala sea único. La prueba de integración comprobó el comportamiento real: dos salas pueden tener el mismo nombre y ambas reciben 201. Una regla de rechazo de duplicados requeriría un cambio funcional nuevo y aprobación del requisito.

## 11. Estado ejecutado de Playwright

El 14 de diciembre de 2026 se ejecutaron 8 pruebas E2E: 4 escritorio a 1280 px y 4 móvil a 360 px.

- Navegación entre los cuatro módulos: aprobada.
- Creación de sala y validaciones locales: aprobada.
- Consulta de disponibilidad y creación de reserva: aprobada.
- Prevención visual de duplicados y conflicto HTTP 409: aprobada.
- Cancelación y reutilización de la franja: aprobada.
- Resultado completo: 8 aprobadas, 0 fallos.
- Capturas y trazas quedan en `frontend/test-results/`.
- Reporte HTML queda en `frontend/playwright-report/`.

Los servidores E2E usan el perfil `test`, H2 en memoria, backend `127.0.0.1:8081` y frontend `127.0.0.1:5174`. No modifican `data/reservasmart.mv.db`.

## 12. Consolidación final

El entorno completo fue ejecutado el 14 de diciembre de 2026:

- Backend: 40 pruebas aprobadas y 0 fallos.
- JaCoCo: 190 líneas cubiertas de 224, 84,82 %.
- Playwright: 8 pruebas aprobadas y 0 fallos.
- Vitest: 0 archivos unitarios frontend encontrados; estado omitido/no ejecutado.
- Vite build: aprobado.

El informe detallado y verificable está en [resultados-pruebas.md](resultados-pruebas.md).
