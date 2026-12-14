# Matriz de trazabilidad de ReservaSmart

Los [criterios de aceptación](requisitos.md) se vinculan con los [contratos REST](arquitectura.md#contratos-rest) y la [evidencia del backend](bitacora-ia.md#verificaciones-del-backend). Las comprobaciones HTTP se ejecutaron contra el servidor local. Las suites automatizadas permanecen pendientes.

El [plan de pruebas de la Actividad 2](actividad2/plan-pruebas.md) amplía los casos previstos. En esta fase se documentaron herramientas, prioridades y valores límite; no se implementaron ni ejecutaron pruebas automatizadas.

## Funcionalidad

| ID | Funcionalidad | Prueba prevista y resultado esperado | Estado |
| --- | --- | --- | --- |
| RF-01 | Administración de salas | PF-01 · MockMvc y JPA. Crear, leer y editar. Rechazar nombre vacío y capacidades 0, negativas o fraccionarias. Impedir la baja con confirmada futura y permitirla tras cancelar. Una edición simultánea debe preservar la baja. | Verificado por HTTP y JPA. MockMvc pendiente |
| RF-02 | Disponibilidad por sala | PF-02 · Reloj fijo. Comprobar diez franjas futuras, filtro por hora, ocupación y sala inactiva. Esperar 400 para fecha u hora pasada explícita y 200 con lista vacía para hoy sin inicios restantes. | Verificado por HTTP con reloj real y controlado |
| RF-03 | Alta de reserva | PF-03 · Aceptar 08:00 y 17:00. Rechazar 07:00, 08:30, 18:00, ayer y sala inactiva. Comparar inicio exacto y un segundo después en Bogotá, incluido cambio de día. | Verificado por HTTP con reloj real y controlado |
| RF-04 | [Integridad y concurrencia](arquitectura.md#integridad-y-concurrencia) | PF-04 · Rechazar duplicado secuencial y simultáneo. Aceptar franjas contiguas y salas distintas. Verificar las carreras descritas abajo. | Verificado por HTTP y SQL. Sincronización interna de transacciones pendiente |
| RF-05 | Historial y detalle | PF-05 · Probar ID, filtros aislados y combinados, orden, registros pasados y lista vacía. | Verificado por HTTP |
| RF-06 | Cancelación y reutilización | PF-06 · Cancelar y volver a reservar dos veces la misma franja. Comprobar historial, repetición sin efectos y rechazo al inicio o después. | Verificado por HTTP y SQL |
| RF-07 | Dashboard | PF-07 · Comparar contadores y orden con cero y más de cinco próximas, cambio de día y cancelación. | Verificado por HTTP con reloj real y controlado |
| RF-08 | [H2 en archivo](arquitectura.md#persistencia-h2) | PF-08 · Reiniciar sobre el mismo archivo temporal con reloj fijo. Comparar salas, IDs, estados y disponibilidad antes y después. | Verificado al reabrir H2 en archivo |

**PF-04.** Usar H2 real y dos transacciones independientes sincronizadas al inicio. Para altas idénticas, esperar un 201, un 409 y una sola confirmada en la base. Para alta y desactivación simultáneas, nunca debe quedar una sala inactiva con confirmada futura. Probar además la restricción única directamente en persistencia.

## Calidad y controles técnicos

| ID | Funcionalidad | Verificación | Estado |
| --- | --- | --- | --- |
| RNF-01 | [Cuatro vistas](arquitectura.md#pantallas-y-navegación) | PN-01 · Revisar idioma, azul corporativo y flujos en ambos anchos con Playwright e inspección visual. | Playwright ejecutado: 8 pruebas en 1280 px y 360 px aprobadas |
| RNF-02 | [Cliente](arquitectura.md#componentes) y [capas](arquitectura.md#capas-del-backend) | PN-02 · Revisar dependencias entre capas y comprobar tráfico REST desde el navegador. | Capas y REST verificados. Navegador pendiente |
| RNF-03 | Validación y errores | PN-03 · MockMvc y JPA. Verificar 400, 404, 409 y fallo controlado 500, mensajes seguros y reversión de cambios. | Verificados los cuatro estados por HTTP. MockMvc pendiente |
| RNF-04 | Consultas locales | PN-04 · Medir el [escenario aprobado](requisitos.md#requisitos-no-funcionales) y contrastar cada máximo con 2 s. | Verificado en local. Máximo 21,06 ms |
| RNF-05 | Cobertura | PN-05 · Comparar el informe agregado de líneas de JaCoCo con la meta del 80 %. | 40 pruebas ejecutadas: 84,82 % de líneas; meta de 80 % cumplida |
| RNF-06 | Instalación y Git | PN-06 · Repetir instalación, migración, arranque y pruebas desde una copia limpia versionada. | Compilación y arranque locales verificados. Copia limpia de Git pendiente |
| RT-01 | Esquema Flyway | PT-01 · Migrar una base vacía y comprobar que un segundo arranque conserva versión y datos. | Verificado en H2 |
| RT-02 | OpenAPI y Swagger UI | PT-02 · Abrir la interfaz y contrastar rutas, DTO y respuestas del esquema con el contrato. | Verificadas 11 operaciones y Swagger UI |

## Pruebas unitarias JUnit Jupiter y Mockito

Se ejecutaron 27 pruebas unitarias el 14 de diciembre de 2026 con Maven, JUnit Jupiter 6.0.3 y Mockito 5.20.0. Resultado: 27 ejecutadas, 0 fallos y 0 errores.

| Alcance | Pruebas relacionadas | Resultado |
| --- | --- | --- |
| Gestión y validación de salas | PT-SAL-01, PT-SAL-02, PT-SAL-03, PT-SAL-04, PT-SAL-05, PT-SAL-06, PT-SAL-07, PT-SAL-08 y PT-SAL-09 | 10 pruebas; aprobado |
| Disponibilidad y horarios | PT-DIS-01, PT-DIS-02, PT-DIS-03, PT-DIS-04, PT-DIS-05, PT-DIS-06, PT-DIS-07 y PT-DIS-08 | 9 pruebas; aprobado |
| Registro y conflictos de reserva | PT-RES-01, PT-RES-03, PT-RES-04 y PT-RES-05 | 4 pruebas; aprobado |
| Cancelación | PT-CAN-01, PT-CAN-02, PT-CAN-04, PT-CAN-05 y PT-CAN-06 | 4 pruebas; aprobado |

El informe JaCoCo generado por `clean verify` cubrió 224 líneas: 122 cubiertas y 102 no cubiertas. Cobertura agregada observada: 55 % de líneas. Este resultado corresponde solo a las pruebas unitarias actuales; no cumple todavía RNF-05 y permanece pendiente hasta integrar las pruebas de integración y controladores.

## Pruebas de integración Spring Boot

Se ejecutaron 13 pruebas de integración el 14 de diciembre de 2026 sobre H2 aislado y MockMvc. Resultado: 13 ejecutadas, 0 fallos y 0 errores.

| Alcance | Pruebas | Resultado |
| --- | --- | --- |
| Salas | IT-SAL-01 a IT-SAL-04 | 4 aprobadas |
| Disponibilidad y reservas | IT-DIS-01, IT-RES-01 a IT-RES-03 | 4 aprobadas |
| Cancelación, filtros e indicadores | IT-CAN-01, IT-HIS-01, IT-DAS-01 | 3 aprobadas |
| Concurrencia real | IT-CON-01 | Aprobada |
| Reinicio con H2 temporal | IT-PER-01 | Aprobada |

Los datos sintéticos se eliminaron o crearon únicamente dentro de H2 en memoria/perfil de prueba o en una base temporal de archivo. Las suites no accedieron a `data/reservasmart.mv.db`.

El resultado agregado de `mvnw.cmd clean verify` fue: 40 pruebas ejecutadas, 0 fallos y 0 errores. JaCoCo cubrió 190 de 224 líneas (84,82 %) y superó RNF-05.