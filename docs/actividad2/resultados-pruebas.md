# Informe consolidado de pruebas - Actividad 2

## 1. Resumen de ejecución

Fecha de consolidación: 14 de diciembre de 2026.

| Nivel | Evidencia ejecutada | Estado |
| --- | --- | --- |
| JUnit 5/Jupiter y Mockito | Suite backend de unidades e integración creada y ejecutada | 40 pruebas backend aprobadas |
| Spring Boot Test/MockMvc/H2 | Las suites de integración usan contexto Spring y H2 real aislado | Incluidas en 40 pruebas backend |
| JaCoCo | Informe agregado generado por Maven `clean verify` | 84,82 % de líneas |
| Playwright | Suite desktop y móvil | 8 aprobadas |
| Vitest frontend | Comando ejecutado sin archivos de prueba bajo `src/` | Omitido: no existen pruebas unitarias frontend |

Comandos finales observados:

```powershell
Set-Location backend
.\mvnw.cmd -B -ntp clean verify

Set-Location ..\frontend
npm.cmd run test:unit
npm.cmd run test:e2e
npm.cmd run build
```

La suite backend final mostró 40 pruebas, 0 fallos y 0 errores. Playwright mostró 8 pruebas, 0 fallos y 0 errores. Vitest terminó con código 0 pero informó explícitamente que no encontró archivos de prueba; por ello se clasifica como omitido/no ejecutado, no como aprobado.

## 2. Evidencia de JaCoCo

Informe generado:

- [Reporte HTML JaCoCo](/C:/Ambientes/Maestria/Proyectos/reservasmart-ai/backend/target/site/jacoco/index.html)
- [Datos XML JaCoCo](/C:/Ambientes/Maestria/Proyectos/reservasmart-ai/backend/target/site/jacoco/jacoco.xml)

Resultado extraído del XML y el reporte HTML:

- Líneas cubiertas: 190.
- Líneas no cubiertas: 34.
- Total de líneas analizadas: 224.
- Cobertura de líneas: 84,82 %.
- Meta RNF-05 de 80 %: cumplida.

No se presentan porcentajes adicionales de instrucciones o ramas como cobertura de líneas.

## 3. Matriz consolidada de casos

### 3.1 Pruebas unitarias JUnit

| ID | Requisito | Tipo | Resultado esperado | Resultado obtenido | Estado | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| HT-01 | RF-02/PT-DIS-04 | Unitaria | 08:00 se acepta en el límite inferior | Hora 8 aceptada | Aprobado | `HorarioTest.aceptaInicioEnPrimerLimite` |
| HT-02 | RF-02/PT-DIS-05 | Unitaria/límite | 08:00 un segundo después produce FRANJA_PASADA | Código FRANJA_PASADA | Aprobado | `HorarioTest.rechazaInicioPasadoPorUnSegundo` |
| HT-03 | RF-02/PT-DIS-06 | Unitaria/negativa | 07:00, 08:30, 17:30, 18:00 y formatos inválidos son INICIO_INVALIDO | Todas rechazadas | Aprobado | `HorarioTest.rechazaFormatosYHorariosFueraDeRango` |
| HT-04 | RF-02/PT-DIS-01/PT-DIS-02 | Unitaria/límite | 10:00:00 inicia en 10 y 10:00:01 avanza a 11 | Resultado 10 y 11 | Aprobado | `HorarioTest.calculaPrimerInicioValidoSinRedondear` |
| HT-05 | RF-02/PT-DIS-03 | Unitaria/límite | Después de 17:00:01 no queda inicio válido | Hora mínima 18 | Aprobado | `HorarioTest.devuelveValorFueraDelDiaDespuesDelUltimoInicio` |
| HT-06 | RF-03/PT-RES-02 | Unitaria/límite | 17:00 es válido | Hora 17 aceptada | Aprobado | `HorarioTest.aceptaUltimoInicio` |
| ST-01 | RF-01/PT-SAL-01 | Unitaria | Crea sala activa y elimina espacios externos del nombre | Sala QA, capacidad 4, activa | Aprobado | `SalaServiceTest.creaSalaActiva` |
| ST-02 | RF-01/PT-SAL-05 | Unitaria | Edita nombre/capacidad sin perder estado activo | Nombre/capacidad actualizados | Aprobado | `SalaServiceTest.editaSalaActiva` |
| ST-03 | RF-01/PT-SAL-07 | Unitaria/negativa | Desactivación con confirmada futura bloqueada | SALA_CON_RESERVAS; sala sigue activa | Aprobado | `SalaServiceTest.impideDesactivarConReservaFutura` |
| ST-04 | RF-01/PT-SAL-08 | Unitaria | Desactivación sin confirmadas vigentes permitida | Sala queda inactiva | Aprobado | `SalaServiceTest.permiteDesactivarSinConfirmadasVigentes` |
| ST-05 | RF-01/PT-SAL-09 | Unitaria/negativa | Sala inexistente produce error de negocio | SALA_NO_ENCONTRADA | Aprobado | `SalaServiceTest.rechazaSalaInexistente` |
| RT-01 | RF-02/PT-DIS-01 | Unitaria | Lista ocho franjas desde el mínimo actual y omite ocupadas | Resultado con 11 ocupada | Aprobado | `ReservaServiceTest.listaFranjasDisponiblesSinHora` |
| RT-02 | RF-02/PT-DIS-07 | Unitaria/negativa | Fecha anterior produce FECHA_PASADA | Error esperado | Aprobado | `ReservaServiceTest.rechazaFechaAnterior` |
| RT-03 | RF-02/PT-DIS-08 | Unitaria | Sala inactiva marca todas las franjas no disponibles | Franja no disponible | Aprobado | `ReservaServiceTest.marcaTodasLasFranjasInactivasComoNoDisponibles` |
| RT-04 | RF-03/PT-RES-01 | Unitaria | Reserva confirma y calcula fin de una hora | CONFIRMADA, 08:00-09:00 | Aprobado | `ReservaServiceTest.registraReservaConfirmada` |
| RT-05 | RF-03/PT-RES-03 | Unitaria/negativa | Sala inactiva produce conflicto y no guarda | SALA_INACTIVA | Aprobado | `ReservaServiceTest.rechazaSalaInactiva` |
| RT-06 | RF-04/PT-RES-04 | Unitaria/negativa | Franja ocupada produce FRANJA_OCUPADA | Sin alta guardada | Aprobado | `ReservaServiceTest.rechazaFranjaOcupada` |
| RT-07 | RF-03/PT-RES-05 | Unitaria/negativa | Inicio pasado produce FRANJA_PASADA | Sin alta guardada | Aprobado | `ReservaServiceTest.rechazaFechaHoraPasada` |
| RT-08 | RF-06/PT-CAN-01 | Unitaria | Cancelación antes del inicio cambia a CANCELADA | Estado cancelado | Aprobado | `ReservaServiceTest.cancelaReservaAntesDelInicio` |
| RT-09 | RF-06/PT-CAN-02 | Unitaria | Repetir cancelación no modifica nada | Estado cancelado conservado | Aprobado | `ReservaServiceTest.cancelacionRepetidaNoModificaOtraReserva` |
| RT-10 | RF-06/PT-CAN-04/PT-CAN-05 | Unitaria/límite | Desde el inicio y después se rechaza cancelar | RESERVA_INICIADA | Aprobado | `ReservaServiceTest.rechazaCancelarDesdeElInicio` |
| RT-11 | RF-06/PT-CAN-06 | Unitaria/negativa | Reserva inexistente produce 404 de negocio | RESERVA_NO_ENCONTRADA | Aprobado | `ReservaServiceTest.rechazaReservaInexistente` |
| VT-01 | RF-01/PT-SAL-03/PT-SAL-04 | Validación | Nombre vacío y capacidad cero/negativa/nula son inválidos | Violaciones detectadas | Aprobado | `ValidacionDtoTest.rechazaNombreYCapacidadInvalidos` |
| VT-02 | RF-01/PT-SAL-02/PT-SAL-05 | Validación/límite | Capacidades 1 e Integer.MAX_VALUE válidas | Sin violaciones | Aprobado | `ValidacionDtoTest.aceptaCapacidadesLimite` |
| VT-03 | RF-01/PT-SAL-06 | Validación/negativa | Edición sin cambios o nombre vacío inválida | Violaciones detectadas | Aprobado | `ValidacionDtoTest.rechazaEdicionSinCambios` |
| VT-04 | RF-03/PT-RES-05 | Validación/negativa | Reserva con sala, fecha y hora nulas inválida | Violaciones detectadas | Aprobado | `ValidacionDtoTest.rechazaReservaConDatosNulos` |
| VT-05 | RF-03/PT-RES-01/PT-RES-02 | Validación | Sala, fecha y 17:00 válidos | Sin violaciones | Aprobado | `ValidacionDtoTest.aceptaReservaValida` |

### 3.2 Pruebas de integración

| ID | Requisito | Tipo | Resultado esperado | Resultado obtenido | Estado | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| IT-SAL-01 | RF-01 | Integración/MockMvc/H2 | Crear y consultar sala conserva datos reales | 201 y 200; datos coinciden | Aprobado | `SalaIntegracionTest.creaYConsultaSalaReal` |
| IT-SAL-02 | RF-01 | Integración/negativa | Nombre/capacidad inválidos producen 400 sin persistencia | 400 VALIDACION; count 0 | Aprobado | `SalaIntegracionTest.rechazaDatosInvalidosDeSala` |
| IT-SAL-03 | RF-01 | Integración | Editar sala conserva el ID y activa | 200; nombre/capacidad persistidos | Aprobado | `SalaIntegracionTest.editaSalaReal` |
| IT-SAL-04 | RF-01 | Integración | Contrato actual permite nombres duplicados | Dos nombres creados con 201 | Aprobado | `SalaIntegracionTest.verificaComportamientoActualDeNombresDuplicados` |
| IT-DIS-01 | RF-02 | Integración/MockMvc/H2 | Disponibilidad retorna diez franjas y ocupa la confirmada | 200; array de diez | Aprobado | `ReservaIntegracionTest.consultaDisponibilidadReal` |
| IT-RES-01 | RF-03 | Integración/MockMvc/H2 | Alta futura confirma y calcula fin | 201 CONFIRMADA 09:00-10:00 | Aprobado | `ReservaIntegracionTest.registraReservaReal` |
| IT-RES-02 | RF-04 | Integración/negativa | Alta duplicada produce 409 | 409 FRANJA_OCUPADA; una reserva | Aprobado | `ReservaIntegracionTest.rechazaReservaDuplicadaReal` |
| IT-RES-03 | RF-03 | Integración/negativa | Sala inactiva rechaza reserva | 409 SALA_INACTIVA; count 0 | Aprobado | `ReservaIntegracionTest.rechazaSalaInactivaReal` |
| IT-CAN-01 | RF-06 | Integración | Cancelar conserva reserva y libera/reutiliza franja | CANCELADA; nueva reserva 201 | Aprobado | `ReservaIntegracionTest.cancelaYLiberarFranjaReal` |
| IT-HIS-01 | RF-05 | Integración | Filtros combinados retornan solo coincidencias | Lista de un elemento | Aprobado | `ReservaIntegracionTest.filtraReservasReal` |
| IT-DAS-01 | RF-07 | Integración | Indicadores separados y próximas reflejan H2 | Totales 1/1/1 y próxima incluida | Aprobado | `ReservaIntegracionTest.verificaIndicadoresReal` |
| IT-CON-01 | RF-04 | Integración/concurrencia | Dos llamadas concurrentes dejan una 201 y una 409 | 201 y 409; una confirmada | Aprobado | `ReservaIntegracionTest.rechazaDobleAltaConcurrenteReal` |
| IT-PER-01 | RF-08 | Integración/persistencia | Reiniciar conserva sala, reserva y hora | Datos coinciden tras segundo arranque | Aprobado | `PersistenciaIntegracionTest.reiniciaSobreBaseTemporalReal` |

### 3.3 Pruebas de interfaz Playwright

| ID | Requisito | Tipo | Resultado esperado | Resultado obtenido | Estado | Evidencia |
| --- | --- | --- | --- | --- | --- | --- |
| PW-NAV-01 | RNF-01/RNF-02 | E2E desktop | Navegar a los cuatro módulos | Los cuatro módulos visibles | Aprobado | Suite desktop, 1280 px |
| PW-SAL-01 | RF-01/RNF-01 | E2E desktop | Validar campos y crear sala ficticia | Validaciones mostradas y sala visible | Aprobado | Suite desktop |
| PW-DIS-01 | RF-02/RNF-02 | E2E desktop | Consultar disponibilidad futura | Franja libre visible | Aprobado | Suite desktop |
| PW-RES-01 | RF-03/RNF-02 | E2E desktop | Registrar reserva y confirmar visualmente | Mensaje de éxito y franja ocupada | Aprobado | Suite desktop |
| PW-CON-01 | RF-04/RNF-03 | E2E desktop | Duplicado no se registra y retorna conflicto | Solicitud HTTP 409 | Aprobado | Suite desktop |
| PW-CAN-01 | RF-06/RNF-02 | E2E desktop | Cancelar y reutilizar franja | Cancelación visible y franja habilitada | Aprobado | Suite desktop |
| PW-MOB-NAV-01 | RNF-01 | E2E móvil | Navegar con menú móvil a 360 px | Los cuatro módulos visibles | Aprobado | Suite mobile, 360 px |
| PW-MOB-SAL-01 | RF-01/RNF-01 | E2E móvil | Crear sala y validar campos a 360 px | Flujo completo y fila visible | Aprobado | Suite mobile |
| PW-MOB-DIS-RES-01 | RF-02/RF-03/RNF-01 | E2E móvil | Consultar y reservar a 360 px | Reserva confirmada y franja ocupada | Aprobado | Suite mobile |
| PW-MOB-CON-01 | RF-04/RNF-03 | E2E móvil | Detectar duplicado desde el navegador | HTTP 409 observado | Aprobado | Suite mobile |
| PW-MOB-CAN-01 | RF-06/RNF-01 | E2E móvil | Cancelar y reutilizar a 360 px | Cancelación y franja libre confirmadas | Aprobado | Suite mobile |

## 4. Correcciones solicitadas y realizadas

| Identificador | Causa encontrada | Corrección realizada | Resultado |
| --- | --- | --- | --- |
| QA-FIX-01 | Override JUnit 5.13.4 incompatibilizaba Spring Test 7 | Se retiró el override y se usa JUnit Jupiter administrado 6.0.3 | Suite backend completa aprobada |
| QA-FIX-02 | Vitest intentaba descubrir archivos Playwright | Se agregó `test.include` limitado a `src/**/*.test.*` y exclusión de `tests/e2e` | Vitest no mezcla suites |
| QA-FIX-03 | Script Playwright resolvía una ruta backend incorrecta | Se normalizó `start-backend-test.ps1` a la raíz backend | Servidor aislado inicia |
| QA-FIX-04 | Video Playwright requería FFmpeg no disponible | Se desactivó video y se conservaron traces/capturas | Suite ejecutable con navegador local |
| QA-FIX-05 | Selectores de Playwright usaban nombre “Crear” inexistente | Se corrigió a “Crear sala” | Suite creó salas |
| QA-FIX-06 | Selector móvil encontraba varias capacidades “5 personas” | Se limitó a la fila cuyo nombre coincide | Suite móvil aprobada |
| QA-FIX-07 | Descarga automática de Chromium falló por conexión | Se permite Chrome local y el script de instalación explícita | Suite ejecutada con Chrome local |

No se corrigió el comportamiento de nombres duplicados porque no está definido como requisito único. Las pruebas documentan que el comportamiento actual permite duplicados en el nombre y no confirman una modificación funcional.

## 5. Evidencias observadas

- Maven backend: 40 pruebas, 0 fallos, 0 errores.
- Playwright desktop: 4 pruebas aprobadas.
- Playwright móvil: 4 pruebas aprobadas.
- Frontend build: Vite completó 2302 módulos y `BUILD SUCCESS`.
- Vitest: ejecutado, 0 archivos encontrados, código 0 con `--passWithNoTests`.
- Capturas Playwright exitosas no conservadas al aprobarse; la configuración conserva capturas/trazas ante fallos.
- Reporte HTML Playwright: `frontend/playwright-report/index.html`.
- Reportes Surefire: `backend/target/surefire-reports/`.

## 6. Pendientes

- Crear pruebas unitarias React reales cuando exista una funcionalidad frontend a probar; el comando Vitest actual no ejecuta archivos.
- Ejecutar pruebas frontend unitarias futuras en el entorno completo.
- Completar pruebas adicionales de RNF-03 con MockMvc si se requieren errores HTTP 404/500 más exhaustivos.
- La descarga automática de Chromium puede depender de acceso externo; Chrome local queda configurado como alternativa.
