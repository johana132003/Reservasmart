# Requisitos de ReservaSmart

Fase 1 ·Una persona gestiona salas de estudio y espacios de trabajo desde un navegador local. Ambos se denominan **sala**. El prototipo usa datos ficticios y excluye autenticación, pagos y servicios externos.

## Reglas de tiempo

- El reloj del servidor en `America/Bogota` determina el día y la hora. Cada reserva ocupa una hora en punto, con diez inicios posibles de 08:00 a 17:00. El fin se excluye del intervalo, de modo que 17:00–18:00 es la última franja.
- Para disponibilidad y registro se admite el inicio exacto y se rechaza cualquier instante anterior al actual, sin redondear. A las 10:00:01, el primer inicio válido es 11:00. El historial sigue siendo consultable.

## Requisitos funcionales

| ID | Función | Criterio de aceptación |
| --- | --- | --- |
| RF-01 | Administrar salas | Crear activa, listar, consultar por ID y editar nombre y capacidad. Exigir nombre no vacío y capacidad entera positiva. Desactivar sin borrar el historial y rechazar la operación si hay confirmadas futuras. |
| RF-02 | Consultar disponibilidad | Elegir sala y fecha, con hora opcional. Rechazar fechas pasadas e inicios pasados explícitos. Sin hora, listar los inicios válidos del día, incluso si no queda ninguno. Una franja está libre si la sala está activa y no hay una confirmada para ese inicio. |
| RF-03 | Registrar reserva | Con sala activa, fecha e inicio válidos y franja libre, asignar ID, calcular el fin y guardar como `CONFIRMADA`. Rechazar entradas inválidas o salas inactivas sin guardar cambios. |
| RF-04 | Evitar duplicados | Dos solicitudes simultáneas para la misma sala, fecha e inicio producen una sola confirmada y un conflicto. Se admiten horas contiguas y el mismo horario en salas distintas. |
| RF-05 | Consultar reservas | Consultar por ID o listar el historial. Combinar filtros opcionales por sala, fecha y estado. Sin coincidencias, mostrar una lista vacía. |
| RF-06 | Cancelar | Pasar de `CONFIRMADA` a `CANCELADA`, conservar el registro y liberar la franja para otra reserva con ID propio. Repetir la cancelación no afecta a la nueva reserva. |
| RF-07 | Ver el dashboard | Mostrar indicadores y próximas reservas según los criterios siguientes. Reflejar altas y cancelaciones al actualizar, incluso con totales en cero. |
| RF-08 | Conservar datos | Al reiniciar con el mismo archivo, se mantienen salas, reservas, identificadores y estados. La disponibilidad refleja los datos conservados y la hora actual. |

### Criterios de desactivación, cancelación e indicadores

- **RF-01 y RF-06.** Una confirmada bloquea la desactivación si su inicio es igual o posterior al instante actual. Pasado el inicio se conserva el registro y deja de bloquear la baja. Solo se puede cancelar antes del inicio.
- **RF-07.** Contar salas activas y reservas confirmadas y canceladas programadas para hoy, por separado. Listar hasta cinco confirmadas desde ahora, incluso de días posteriores, por fecha, hora e ID ascendente.

## Requisitos no funcionales

Los tamaños de pantalla, el escenario de medición y la unidad de cobertura definen cómo evaluar los objetivos.

| ID | Criterio de aceptación |
| --- | --- |
| RNF-01 | Las cuatro vistas usan una interfaz corporativa azul en español. A 360 y 1280 px se completan los flujos sin controles recortados ni desplazamiento horizontal de página. |
| RNF-02 | El cliente React consume la API REST del monolito por capas. Solo el backend accede a los datos. |
| RNF-03 | Validar en servidor, mantener la integridad ante conflictos y devolver errores en español sin detalles internos ni cambios parciales. |
| RNF-04 | Objetivo inferior a 2 s por consulta local. Medir el tiempo HTTP completo de cada listado, disponibilidad y dashboard en 30 solicitudes consecutivas por operación tras calentamiento, con 10 salas y 1 000 reservas sintéticas. Registrar el máximo por operación y el entorno. |
| RNF-05 | Objetivo de al menos 80 % de líneas del backend cubiertas según el informe agregado de JaCoCo tras pruebas unitarias y de integración. |
| RNF-06 | Desde una copia limpia de Git, reproducir la instalación, las migraciones y el arranque con versiones documentadas, Maven Wrapper y `npm ci`, sin archivos locales previos. |

La [matriz de trazabilidad](matriz-trazabilidad.md) identifica las pruebas previstas y su estado.
