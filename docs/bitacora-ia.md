# Bitacora de interacciones de IA

Registro cronologico de decisiones y trabajo asistido por IA. Las validaciones se anotan solo despues de ejecutarlas.
# - Interaccion 1: preparacion y verificacion

**Objetivo:** inspeccionar el repositorio, comprobar el entorno, evaluar compatibilidad y preparar las reglas y documentos iniciales. No generar codigo de backend ni frontend.

**Estado inicial:** el directorio de trabajo contenia solo `.git/`; Git informo que la rama `main` no tiene commits.

**Versiones observadas en Windows 11 amd64:**

- Java: 25.0.2 LTS (Oracle HotSpot 64-bit).
- Maven: Apache Maven 3.9.16.
- Node.js: 24.15.0.
- npm: 11.12.1.
- Git: 2.47.1.windows.2.

**Hallazgos y decisiones documentadas:** Java 25 y Maven satisfacen los requisitos publicados por Spring Boot 4.0.10 y 4.2.0. La linea 4.0.x tiene soporte OSS hasta diciembre de 2026; Boot 4.2.0 es la version estable mas reciente consultada. Springdoc alinea 3.0.x con Boot 4.0.x y 3.3.x con Boot 4.2.x. La eleccion entre conservar Boot 4.0.x por el planteamiento academico o adoptar 4.2.0 queda pendiente de aprobacion.

**Archivos preparados:** `AGENTS.md`, `.gitignore`, `docs/entorno-desarrollo.md`, `docs/plan-desarrollo.md`, `docs/matriz-trazabilidad.md` y este registro.

**Comandos ejecutados:** `java -version`, `mvn -version`, `node --version`, `npm --version`, `git --version`, `git status --short --branch` y `git rev-parse --show-toplevel`. La consulta inicial `git check-ignore -v .gitignore` devolvio codigo 1 porque el archivo aun no existia.

**Pruebas de aplicacion:** no ejecutadas; no existe codigo de aplicacion y esta interaccion solo prepara documentacion y configuracion de Git.

**Validacion documental:** la primera pasada detecto espacios finales en `docs/entorno-desarrollo.md`; se corrigieron. La segunda pasada confirmo la existencia de los seis archivos, que `.env`, `target/app.jar`, `data/reservasmart.mv.db` y `material-academico/guia.pdf` son ignorados, que `.env.example` no se ignora y que no quedan espacios finales en los archivos comprobados.

**Pendiente:** revisar y aprobar los documentos; decidir la linea de Spring Boot; aprobar la fase de analisis de requisitos antes de iniciarla.

##   — Interacción 2. Requisitos y arquitectura

El usuario aprobó la fase 0, autorizó las fases 1 y 2 y eligió Spring Boot 4.0.x. Se crearon `docs/requisitos.md` y `docs/arquitectura.md`. Se actualizaron `docs/matriz-trazabilidad.md`, `docs/plan-desarrollo.md` y esta bitácora. Se conservó el inventario inicial.

La revisión de fuentes oficiales respalda la compatibilidad documental de las versiones candidatas. Se propuso coordinar las operaciones por sala y garantizar en H2 una única confirmación por franja. Las fuentes y el riesgo de fin de soporte se detallan en la sección de compatibilidad del diseño.

**Comprobaciones ejecutadas.** Se usaron `Get-Location`, `Get-ChildItem`, `Get-Content`, `Select-String`, `ConvertTo-Json`, `git status` y `git check-ignore`. Tras adaptar la lectura de texto de PowerShell, la revisión documental comprobó los cinco entregables, enlaces locales, tablas y correspondencia de los 8 RF, 6 RNF y 4 RT con sus pruebas. RT-04 confirmó las exclusiones de Git y la excepción de `.env.example`.

**Pendiente.** Las otras 17 verificaciones siguen sin ejecutar. No se generó código ni se instalaron dependencias. Quedan por aprobar los criterios propuestos y el diseño, y por autorizar la fase 3. Al iniciarla se volverá a comprobar el mantenimiento de 4.0.x.

##   — Interacción 3. Diseño para aprobación

El usuario aprobó los requisitos y autorizó el diseño. Se completó `docs/arquitectura.md` con el árbol previsto, responsabilidades por paquete, relación Sala–Reserva, prevención de duplicados, contratos REST, navegación y configuración de H2. Se eligió `backend/` como directorio de trabajo para mantener la base en `data/` al reiniciar. Se consultaron las guías oficiales de H2, Spring Boot y Spring Data JPA enlazadas en el diseño.

Se registró la aprobación en `docs/requisitos.md` y `docs/plan-desarrollo.md` sin cambiar los criterios. Se actualizaron los enlaces de `docs/matriz-trazabilidad.md` y esta bitácora.

**Verificación documental.** Se ejecutaron `Get-ChildItem`, `Get-Content`, `Select-String`, `ConvertTo-Json`, `git status` y `git check-ignore`. Se comprobaron 5 paquetes, 11 operaciones REST, 4 vistas, 17 enlaces locales y 18 filas de trazabilidad. Git confirmó que excluye `data/reservasmart.mv.db`.

El diseño queda pendiente de aprobación. La fase 3 sigue sin autorización. No se generó código ni se ejecutaron pruebas de aplicación. Las 17 verificaciones pendientes conservan su estado.

##   — Interacción 4. Backend

El usuario aprobó el diseño y autorizó el backend completo. Se crearon `backend/` (24 archivos Java, POM, Maven Wrapper, configuración y dos migraciones) y [README.md](../README.md). Se actualizaron arquitectura, plan, matriz y bitácora. Las decisiones previas quedaron en el [diseño](arquitectura.md).

Se confirmaron Java 25.0.2, Maven 3.9.16, Boot 4.0.10 y springdoc 3.0.3. El primer intento de Maven no pudo crear su caché en la raíz del disco dentro del entorno restringido. Con el repositorio local autorizado se resolvieron las dependencias. Flyway 11.14.1 advierte que H2 2.4.240 supera la versión verificada por Flyway (2.3.232). Las migraciones se aplicaron sin errores.

### Verificaciones del backend

| Alcance | Resultado observado |
| --- | --- |
| Compilación y arranque | `mvnw.cmd -B -ntp clean package` produjo `BUILD SUCCESS`. El JAR arrancó en localhost:8080. Swagger UI y OpenAPI respondieron 200. Se contrastaron 11 operaciones, sus respuestas de éxito y 8 esquemas de datos. |
| PF-01 a PF-07 y PN-03 | Se comprobaron por HTTP altas, cambios parciales, bajas, disponibilidad, filtros, historial, límites, cancelaciones, dashboard y errores 400, 404 y 409. Se corrigieron la conversión de números a nombres, las fechas en arreglos, los nombres de solo espacios Unicode y los mensajes de edición. Un fallo inducido en el reloj aislado devolvió 500 sin detalles internos. |
| PF-04 y PF-06 | Dos altas HTTP paralelas devolvieron 201 y 409, con una sola confirmada. La carrera alta/baja devolvió 409 y 200 respectivamente. La edición simultánea preservó la baja. H2 rechazó un duplicado directo con SQLState 23505. Dos ciclos de cancelación y reutilización conservaron dos canceladas y una confirmada. |
| Límites de Bogotá | Con reloj controlado se aceptó 08:00 en punto y se rechazó ese inicio un segundo después. Se impidió cancelar desde el inicio. A las 17:00:01 no quedaban franjas. El dashboard cambió de día a medianoche y el historial siguió accesible. También se aceptó 17:00 y se rechazaron 07:00, 08:30 y 18:00. |
| PF-08 y PT-01 | Tras reiniciar sobre el mismo archivo temporal coincidió la huella SHA-256 de 9 salas, 12 reservas y 90 franjas. Flyway mantuvo la versión 2. Se repitió la comparación con reloj fijo en otro archivo. La base de demostración se inicializó aparte con cuatro salas y cuatro reservas ficticias. |
| PN-04 | Windows 11 amd64, JDK 25, cliente Node 24.15.0 en localhost. Con 10 salas y 1 000 reservas se hicieron 5 consultas de calentamiento y 30 mediciones HTTP secuenciales por operación, incluida la lectura del cuerpo. Máximos en ms de 8,12 para salas, 21,06 para reservas, 6,93 para disponibilidad y 7,67 para dashboard. |

**Comandos y herramientas.** PowerShell para lectura y control de procesos, `java -version`, `mvn -version`, `mvn wrapper:wrapper` con el complemento 3.3.4, `mvnw.cmd dependency:tree`, `mvnw.cmd package`, compilación limpia y `java -jar target/reservasmart-1.0.0.jar`. Se usaron H2 Shell, Node, `jar`, `javap` y JShell para comprobaciones locales. JShell requirió habilitar los módulos del JDK para el arranque de verificación. Se revisaron `git status` y `git check-ignore`.

**Cierre.** El JAR se inició dos veces con su configuración definitiva. En el segundo arranque Flyway no encontró migraciones pendientes y las consultas devolvieron las mismas cuatro salas y cuatro reservas. Se detuvieron los procesos de verificación con `Stop-Process` y se confirmó que el puerto 8080 quedó libre. Se comprobaron 27 enlaces locales y las 18 filas de la matriz.

**Pendiente.** Revisar el backend. Las comprobaciones se realizaron sin agregar pruebas unitarias, cobertura, CI/CD ni frontend. La [matriz](matriz-trazabilidad.md) mantiene identificadas las verificaciones que faltan.

##   — Interacción 5. Plan de pruebas de la Actividad 2

Se analizó el proyecto existente sin modificar código fuente ni generar pruebas. Se revisaron `AGENTS.md`, manifiestos Maven/npm, requisitos, arquitectura, controladores, servicios, repositorios, entidades/migraciones, configuración de H2 y las cuatro vistas React.

**Resultado.** Se creó [docs/actividad2/plan-pruebas.md](actividad2/plan-pruebas.md) con objetivos, alcance, prioridades P0/P1/P2, estrategia por niveles, datos sintéticos, reloj controlado, matriz positiva/negativa/límite y herramientas compatibles con las versiones reales.

**Hallazgos documentados.** Las dependencias del backend no incluyen actualmente `spring-boot-starter-test` ni JaCoCo; el frontend no incluye Vitest, React Testing Library ni Playwright. La implementación existente tiene reglas críticas en `ReservaService`, `SalaService`, `Horario`, repositorios JPA y restricción única H2. Los riesgos prioritarios son concurrencia, precisión horaria, desactivación con reservas futuras, cancelación en el instante de inicio, reinicio/persistencia e indicadores por día.

**Comandos ejecutados.** Inspección mediante `Get-ChildItem`, `Get-Content`, búsquedas `Select-String` y revisión de archivos. No se ejecutaron compilaciones, instalaciones, servidores ni pruebas de aplicación, porque esta actividad se limitó al plan y no autorizó modificar implementación ni generar pruebas.

**Pendiente.** Presentar el plan para revisión y obtener aprobación explícita antes de crear dependencias, archivos de prueba, configuración JaCoCo o suites frontend/E2E.
