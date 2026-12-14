# Arquitectura de ReservaSmart

Fase 2 · Diseño aprobado el 14 de diciembre de 2026, basado en los [requisitos aprobados](requisitos.md).

## Componentes

**Navegador con React → API REST de Spring Boot → H2 en archivo.** El cliente y el servidor se ejecutan por separado en la máquina local. Vite redirige `/api` al backend. Ambos escuchan solo en la interfaz de bucle local. El monolito concentra las reglas y las transacciones en un proceso, único responsable de acceder a H2.

## Estructura de directorios

Distribución del proyecto por fases. El directorio `data/` se crea al ejecutar la aplicación y queda fuera de Git. En las fases 3 y 4 se implementa únicamente el backend. Una segunda migración de Flyway carga datos ficticios una sola vez para conservar las ediciones y cancelaciones al reiniciar.

```text
reservasmart-ai/
├── backend/                         Maven Wrapper y pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/reservasmart/
│       │   │   ├── controller/
│       │   │   ├── service/
│       │   │   ├── repository/
│       │   │   ├── entity/
│       │   │   └── dto/
│       │   └── resources/           Configuración de Spring Boot
│       │       └── db/migration/    Migraciones de Flyway
│       └── test/java/com/reservasmart/
├── frontend/                        Vite, package.json y package-lock.json
│   └── src/
│       ├── pages/                   Cuatro vistas con React Router
│       ├── components/              Navegación y controles compartidos
│       └── api/                     Peticiones HTTP y lectura de errores
├── data/                            Archivo local de H2
└── docs/                            Diseño y trazabilidad
```

## Capas del backend

Las peticiones siguen el recorrido `controller → service → repository`. Las entidades representan la persistencia y los DTO definen el contrato público.

| Paquete | Responsabilidad |
| --- | --- |
| `controller` | Recibir solicitudes de salas, reservas y dashboard. Validar los DTO y traducir resultados y errores a HTTP con un manejador común. |
| `service` | Aplicar reglas y coordinar transacciones. El servicio de salas administra el catálogo. El de reservas calcula disponibilidad, registra, consulta y cancela. El del dashboard reúne los indicadores. |
| `repository` | Consultar y guardar con Spring Data JPA. Un repositorio por entidad permite buscar por filtros, contar reservas y bloquear una sala al modificarla. |
| `entity` | Mapear Sala, Reserva y su relación. El estado de la reserva se almacena por nombre para preservar su significado. |
| `dto` | Separar los campos editables de los datos de salida. Así el cliente no puede asignar estados, modificar el fin ni recibir el historial completo al consultar una sala. |

## Modelo de datos

**Sala 1 — 0..N Reserva.** Cada reserva referencia exactamente una sala. Reserva mantiene la relación JPA de muchos a uno mediante `sala_id`. El historial se consulta por esa clave, sin cargar todas las reservas al leer una sala. Todos los campos son obligatorios salvo la columna calculada de ocupación.

| Entidad | Campos y restricciones |
| --- | --- |
| Sala | `id` entero largo generado, clave primaria. `nombre` debe contener texto después de quitar espacios. `capacidad` entero positivo y `activa` booleano inicialmente verdadero. La baja lógica conserva el historial. |
| Reserva | `id` entero largo generado, clave primaria. `sala_id` clave foránea a Sala sin borrado en cascada. `fecha` fecha local, `hora_inicio` entero de 8 a 17 y `estado` limitado a `CONFIRMADA` o `CANCELADA`. El fin se obtiene sumando una hora. |

Flyway define claves, obligatoriedad y restricciones de dominio en H2. El servicio valida antes de guardar y rechaza horas con minutos distintos de cero antes de convertirlas a enteros. Las reglas que dependen de la hora actual se evalúan en el servidor para que el historial siga siendo válido.

### Integridad y concurrencia

La hora entera y la duración fija reducen todo solapamiento a la coincidencia de sala, fecha e inicio. En H2, `hora_confirmada` se calcula con la hora de inicio para confirmadas y con nulo para canceladas. Una [restricción única con nulos distintos](https://h2database.com/html/grammar.html#nulls_distinct) sobre `(sala_id, fecha, hora_confirmada)` permite múltiples cancelaciones históricas y una sola confirmación por franja.

1. **Bloquear la sala.** Al editar, desactivar, reservar o cancelar, el servicio abre una transacción y solicita un [bloqueo de escritura JPA](https://docs.spring.io/spring-data/jpa/reference/4.0/jpa/locking.html) (`PESSIMISTIC_WRITE`) sobre la fila de Sala. Para cancelar, primero consulta solo el ID de la sala y lee la reserva después del bloqueo.
2. **Validar con datos actuales.** Consultar el reloj inyectable en `America/Bogota` después de adquirir el bloqueo. Para reservar, exigir sala activa, inicio igual o posterior al instante actual y franja libre. Impedir la desactivación si existe una confirmada con inicio igual o posterior a ese instante. La consulta de disponibilidad no retiene la franja.
3. **Guardar o revertir.** Ante dos altas idénticas sobre una franja libre se espera un 201 y un 409. Tanto la detección de ocupación como la infracción de la clave única de franja producen el mismo conflicto. Al cancelar antes del inicio, la columna calculada pasa a nulo y la franja se libera al confirmar la transacción. Si la reserva ya estaba cancelada, se devuelve sin modificar ninguna otra.

## Persistencia H2

| Decisión | Configuración prevista y motivo |
| --- | --- |
| Archivo local | H2 embebida en el único proceso del backend. La [configuración](../backend/src/main/resources/application.properties) usa `jdbc:h2:file:../data/reservasmart;DB_CLOSE_ON_EXIT=FALSE`. Mantener `backend/` como directorio de trabajo también en el IDE para que la [ruta relativa de H2](https://h2database.com/html/features.html#database_url) apunte siempre a `data/reservasmart.mv.db`. |
| Esquema | Al arrancar, Flyway aplica las migraciones pendientes de `classpath:db/migration`. Con [`spring.jpa.hibernate.ddl-auto` en `validate`](https://docs.spring.io/spring-boot/4.0/how-to/data-initialization.html), Hibernate comprueba el mapeo y Flyway es el único responsable de modificar el esquema. |
| Aislamiento | Mantener credenciales y ajustes locales fuera de Git. Las pruebas de reinicio usarán un archivo temporal independiente, que se volverá a abrir para comparar datos y disponibilidad (PF-08). |

## Contratos REST

La API usa la ruta base `/api` y JSON. Los identificadores son enteros positivos. Las fechas se expresan como `AAAA-MM-DD` y las horas locales como `HH:mm` en formato de 24 horas. Los listados devuelven arreglos. Los campos de consulta marcados con `?` son opcionales.

| Método y ruta | Entrada | Respuesta correcta |
| --- | --- | --- |
| POST `/salas` | `nombre`, `capacidad` | 201 Sala |
| GET `/salas` | Sin cuerpo | 200 Lista de salas activas e inactivas |
| GET `/salas/{id}` | Sin cuerpo | 200 Sala |
| PATCH `/salas/{id}` | `nombre` y/o `capacidad`, al menos uno | 200 Sala actualizada |
| PATCH `/salas/{id}/desactivar` | Sin cuerpo | 200 Sala inactiva |
| GET `/salas/{id}/disponibilidad` | Consulta `fecha`, `inicio?` | 200 `salaId`, `fecha`, `activa` y `franjas` con `inicio`, `fin` y `disponible` |
| POST `/reservas` | `salaId`, `fecha`, `inicio` | 201 Reserva confirmada |
| GET `/reservas` | Consulta `salaId?`, `fecha?`, `estado?` | 200 Reservas por fecha, inicio e ID ascendentes |
| GET `/reservas/{id}` | Sin cuerpo | 200 Reserva |
| PATCH `/reservas/{id}/cancelar` | Sin cuerpo | 200 Reserva cancelada, también al repetir |
| GET `/dashboard` | Sin cuerpo | 200 `salasActivas`, `confirmadasHoy`, `canceladasHoy` y `proximas` (Reservas de RF-07) |

**DTO de salida.** Sala incluye `id`, `nombre`, `capacidad` y `activa`. Reserva incluye `id`, `salaId`, `fecha`, `inicio`, `fin` y `estado`. El servidor controla identificadores, fin y estados.

**Errores.** Devolver `codigo`, `mensaje` y, si corresponde, `campos` con errores de validación. Usar 400 para datos inválidos o una franja pasada solicitada explícitamente, 404 para un recurso inexistente, 409 para una franja ocupada, sala inactiva al reservar o transición impedida y 500 con mensaje genérico para fallos inesperados.

**Documentación interactiva.** OpenAPI en `/v3/api-docs` y Swagger UI en `/swagger-ui.html`, fuera de `/api`.

## Pantallas y navegación

React Router mantiene un menú común con cuatro destinos. Bootstrap permite adaptar los controles al ancho de pantalla y aplicar la identidad azul. Los textos y mensajes se presentan en español.

| Pantalla y ruta | Flujo |
| --- | --- |
| Inicio · `/` | Ver el total de salas activas, las reservas confirmadas y canceladas de hoy y hasta cinco próximas confirmadas. Abrir una de ellas en el detalle de Reservas. |
| Salas · `/salas` | Listar y consultar salas. Crear, editar y desactivar desde la misma vista. Mostrar el motivo si una reserva impide la baja. |
| Disponibilidad · `/disponibilidad` | Elegir sala y fecha, con hora opcional. Mostrar franjas libres y ocupadas o indicar que la sala está inactiva. Permitir reservar solo una franja libre y volver a consultar tras el alta o un conflicto. |
| Reservas · `/reservas` | Filtrar por sala, fecha y estado, abrir el detalle por ID y cancelar antes del inicio. Actualizar el listado tras la cancelación. |

Cada vista consulta la API al entrar para reflejar los cambios de las demás. Los formularios y detalles se resuelven dentro de la vista correspondiente. El registro desde el dashboard y el historial conduce a Disponibilidad, donde se confirma una franja libre. Así se mantiene un solo flujo de alta.

En la fase 5 se usa React con JavaScript, Bootstrap y un menú lateral plegable en móvil. Las tablas se adaptan a pantallas estrechas. El cliente muestra las horas de Bogotá y respeta los estados devueltos por el servidor. Vite en `localhost:5173` redirige `/api` al backend local del puerto 8080. La API es la única fuente de datos persistentes. Los filtros y avisos pertenecen a la interfaz.

## Compatibilidad

El 14 de diciembre de 2026 se verificaron las dependencias del [backend](../backend/pom.xml) con Maven Wrapper 3.3.4, Maven 3.9.16 y Java 25.0.2. Las versiones del [cliente](../frontend/package.json) se fijaron en [package-lock.json](../frontend/package-lock.json) y se instalaron con Node 24.15.0 y npm 11.12.1. Véase el [inventario inicial](entorno-desarrollo.md).

| Conjunto | Decisión y fundamento |
| --- | --- |
| Servidor | Mantener la línea solicitada 4.0.x. [Spring Boot 4.0.10](https://docs.spring.io/spring-boot/4.0/system-requirements.html) admite Java 25 y Maven 3.9.16. Su [BOM](https://docs.spring.io/spring-boot/4.0/appendix/dependency-versions/coordinates.html) gestiona Spring Data JPA 4.0.9, H2 2.4.240 y Flyway 11.14.1. Usar el [starter de Flyway para archivo](https://docs.spring.io/spring-boot/4.0/how-to/data-initialization.html). |
| API | La [matriz de springdoc](https://springdoc.org/) asigna 3.0.x a Boot 4.0.x. Se verificó [3.0.3](https://github.com/springdoc/springdoc-openapi/releases/tag/v3.0.3) con Web MVC y Swagger UI. |
| Cliente | [React](https://registry.npmjs.org/react/latest) y [React DOM](https://github.com/facebook/react/blob/v19.3.1/packages/react-dom/package.json) 19.3.1 cumplen el mínimo 19.2.7 de [React Router 8.5.4](https://github.com/remix-run/react-router/blob/main/packages/react-router/package.json). Se compiló con [Vite 8.4.3](https://vite.dev/guide/), [plugin React 6.3.1](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react/package.json) y [Bootstrap 5.3.9](https://getbootstrap.com/docs/5.3/getting-started/vite/). Los iconos de Lucide y la tipografía Plus Jakarta Sans se empaquetan localmente para evitar servicios externos. |

Se conserva Spring Boot 4.0.10 según la línea aprobada. El inventario sitúa el fin del [soporte comunitario de 4.0.x](https://spring.io/projects/spring-boot#support) en diciembre de 2026. Volver a comprobarlo antes de actualizar. Flyway 11.14.1 advierte que su última versión de H2 verificada es 2.3.232. Se conserva H2 2.4.240 gestionada por Spring Boot tras comprobar migraciones, unicidad y reinicio en el entorno local.
