# ReservaSmart

Aplicación web local para administrar salas de estudio y espacios de trabajo, consultar franjas y gestionar reservas. El cliente React se conecta al backend Spring Boot. El prototipo usa datos ficticios y se ejecuta sin autenticación.

## Ejecución en Windows

Se necesitan un JDK 25 y Node.js con npm. Se verificó con Node 24.15.0 y npm 11.12.1. La instalación inicial necesita acceso a Maven Central y al registro npm. El Wrapper descarga Maven 3.9.16 y las dependencias.

### 1. Backend en el puerto 8080

Desde la raíz del repositorio, en PowerShell, ejecuta estos comandos en orden. Continúa después de que Maven indique `BUILD SUCCESS`.

```powershell
Set-Location backend
java -version
.\mvnw.cmd -B -ntp package
java -jar target/reservasmart-1.0.0.jar
```

Cuando aparezca `Started ReservaSmartApplication`, abre [Swagger UI](http://localhost:8080/swagger-ui.html) para consultar y ejecutar las 11 operaciones. También puedes abrir [salas](http://localhost:8080/api/salas), [dashboard](http://localhost:8080/api/dashboard) o el [contrato OpenAPI](http://localhost:8080/v3/api-docs). El puerto 8080 debe estar libre.

Para detener el servidor usa `Ctrl+C`. Para volver a iniciarlo sin cambios, repite el comando `java -jar` desde `backend/`.

### 2. Frontend en el puerto 5173

Con el backend en ejecución, abre otra terminal PowerShell en la raíz del repositorio. Instala las versiones del [archivo de bloqueo](frontend/package-lock.json) e inicia Vite.

```powershell
Set-Location frontend
npm.cmd ci
npm.cmd run dev
```

Abre [ReservaSmart](http://localhost:5173/). Vite requiere el puerto 5173 libre y redirige `/api` a `http://localhost:8080`. Para posteriores inicios basta con `npm.cmd run dev` desde `frontend/` si las dependencias no han cambiado. Usa `Ctrl+C` para detener Vite.

Para verificar la compilación, ejecuta `npm.cmd run build` en `frontend/`. El resultado queda en `frontend/dist/`. El proxy de desarrollo se configura en [vite.config.js](frontend/vite.config.js).

## Uso de la interfaz

- **Dashboard** muestra los indicadores de hoy y las cinco próximas reservas como máximo. Selecciona una fila para ver el detalle.
- **Salas** permite crear, consultar, editar y desactivar una sala. Si tiene reservas futuras confirmadas, el servidor impide la baja.
- **Disponibilidad** permite elegir sala, fecha y una hora opcional. Pulsa **Consultar**, elige una franja libre y confirma la reserva. **Nueva reserva** abre esta misma vista.
- **Reservas** permite combinar filtros por sala, fecha y estado. Abre el detalle o cancela una reserva antes del inicio. Al confirmar la cancelación se libera la franja y se conserva el historial.

Todos los horarios corresponden a Bogotá. Al recargar, el cliente vuelve a consultar los datos guardados por el backend.

## Datos y uso de la API

- H2 guarda la información en `data/reservasmart.mv.db` bajo la raíz del proyecto. El directorio de trabajo debe ser `backend/` también en el IDE, porque la ruta de conexión es relativa. Mantén una sola instancia abierta sobre ese archivo.
- Flyway crea el esquema y carga una sola vez cuatro salas y cuatro reservas de ejemplo para los dos días posteriores al primer arranque. Hibernate valida el esquema. Los reinicios conservan las modificaciones y cancelaciones.
- En Swagger UI, consulta `GET /api/salas/{id}/disponibilidad` para una fecha futura. Elige una franja libre y envía `salaId`, `fecha` e `inicio` a `POST /api/reservas`. Las horas de inicio van de 08:00 a 17:00 en punto, en `America/Bogota`.
- Una confirmación concurrente puede ocupar la franja antes del registro. Si recibes `409 FRANJA_OCUPADA`, vuelve a consultar la disponibilidad. Para liberarla antes del inicio usa `PATCH /api/reservas/{id}/cancelar` con el ID de la reserva.

Consulta los [requisitos](docs/requisitos.md), la [arquitectura y los contratos](docs/arquitectura.md) y las [verificaciones realizadas](docs/bitacora-ia.md).

## Pruebas end-to-end con Playwright

Desde `frontend/`, las pruebas E2E usan un backend aislado en `127.0.0.1:8081`, H2 en memoria y Vite en `127.0.0.1:5174`. No escriben en `data/reservasmart.mv.db`.

Instalación inicial:

```powershell
Set-Location frontend
npm.cmd ci
npm.cmd run test:e2e:install
```

El entorno puede instalar Chromium. Si esta máquina dispone de Chrome instalado en `C:\Program Files\Google\Chrome\Application\chrome.exe`, `playwright.config.js` usa ese ejecutable para evitar depender de una descarga adicional.

Ejecutar las pruebas:

```powershell
npm.cmd run test:e2e
```

Ejecutar solo escritorio o móvil:

```powershell
npm.cmd run test:e2e -- --project=desktop
npm.cmd run test:e2e -- --project=mobile
```

Abrir el reporte HTML generado:

```powershell
npm.cmd run test:e2e:report
```

El reporte queda en `frontend/playwright-report/`, las capturas y trazas de fallo en `frontend/test-results/`. Los resultados se limpian al iniciar una ejecución nueva y los datos ficticios reciben nombres únicos.
