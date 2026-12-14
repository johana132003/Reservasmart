# ReservaSmart

ReservaSmart es una aplicación web de gestión de reservas de salas de estudio y espacios de trabajo. Permite administrar salas, consultar su disponibilidad, registrar y cancelar reservas y visualizar indicadores en un panel principal.

El proyecto se desarrolla como prototipo académico mediante asistentes de programación basados en inteligencia artificial.

## 1. Tecnologías

| Componente | Tecnología |
|---|---|
| Backend | Java 25 LTS, Spring Boot y Spring Data JPA |
| Frontend | React, Vite y Bootstrap |
| Base de datos | H2 con persistencia local |
| Gestión de dependencias | Maven y npm |
| Comunicación | API REST y JSON |
| Pruebas automatizadas (Actividad 2) | JUnit, Mockito, Spring Boot Test, MockMvc y Playwright; JaCoCo si está configurado |

## 2. Requisitos previos

Para ejecutar la plataforma en un equipo Windows se requiere:

- Java JDK 25 (entorno de desarrollo: 25.0.2).
- Apache Maven (entorno de desarrollo: 3.9.16).
- Node.js (entorno de desarrollo: 24.15.0) y npm (11.12.1).
- Visual Studio Code u otro editor de código (opcional).
- Conexión a Internet para descargar las dependencias en la primera ejecución.

Verificar las herramientas desde una terminal CMD o PowerShell:

```bash
java -version
mvn -version
node -v
npm -v
```

Maven debe utilizar el JDK 25. No se requiere instalar un servidor de base de datos independiente ni disponer de una clave de API de inteligencia artificial para ejecutar la plataforma.

## 3. Obtener el código fuente

Descomprimir el archivo ZIP entregado en una carpeta local. Si el proyecto se entrega mediante GitHub, descargar o clonar el repositorio indicado en el informe técnico.

Abrir la carpeta raíz del proyecto en Visual Studio Code, mediante **Archivo > Abrir carpeta**.

La estructura mínima esperada es:

```text
ReservaSmart/
├── backend/
│   ├── pom.xml
│   └── src/
├── frontend/
│   ├── package.json
│   └── src/
└── README.md
```

El archivo `package-lock.json`, cuando esté incluido, permite reproducir las dependencias del frontend. La documentación adicional puede encontrarse en `docs/`.

## 4. Ejecutar el backend

Abrir una primera terminal desde la raíz del proyecto (`Terminal > Nueva terminal` en Visual Studio Code).

```bash
cd backend
mvn spring-boot:run
```

Maven descargará las dependencias necesarias y ejecutará la aplicación Spring Boot. Esperar a que la consola indique que la aplicación ha iniciado correctamente.

Dirección local prevista del backend: `http://localhost:8080`.

Mantener esta terminal abierta durante el uso de la plataforma.

## 5. Ejecutar el frontend

Abrir una segunda terminal desde la raíz del proyecto, sin detener el backend.

```bash
cd frontend
npm install
npm run dev
```

Si el proyecto incluye `package-lock.json`, puede utilizarse `npm ci` en lugar de `npm install` para instalar las versiones registradas de las dependencias.

Vite mostrará en la terminal la dirección local de la aplicación. La dirección prevista es:

**http://localhost:5173**

Abrir esta dirección en el navegador. Si Vite informa de otro puerto, utilizar la URL que aparece en su consola.

## 6. Acceso y funcionamiento

Con ambos servicios activos, el frontend se comunica con el backend mediante la API REST y el backend gestiona la información almacenada en H2.

| Servicio | Dirección prevista |
|---|---|
| Interfaz web | http://localhost:5173 |
| Backend | http://localhost:8080 |

Para comprobar el funcionamiento de la plataforma:

1. Acceder al panel principal.
2. Crear una sala desde el módulo de gestión de salas.
3. Consultar su disponibilidad para una fecha futura.
4. Registrar una reserva en una franja disponible.
5. Consultar la reserva y comprobar que la franja no admite una reserva duplicada.
6. Cancelar la reserva y verificar que la franja vuelve a estar disponible.

Estas operaciones constituyen una guía de verificación funcional manual, no resultados de pruebas ya ejecutadas.

## 7. Base de datos

H2 es una base de datos integrada en el backend. No requiere instalar ni iniciar otro servicio. La configuración prevista utiliza almacenamiento en archivo para conservar los registros de salas y reservas después de reiniciar la aplicación.

La ubicación exacta del archivo y las propiedades de conexión pueden consultarse en la configuración de Spring Boot, dentro de `backend/src/main/resources/`.

No eliminar los archivos de la base de datos si se desea conservar la información registrada. Utilizar datos ficticios para las demostraciones académicas.

## 8. Detener y reiniciar la aplicación

Para detener la plataforma, presionar `Ctrl + C` en cada una de las dos terminales.

Para volver a iniciarla, ejecutar `mvn spring-boot:run` desde `backend/` y `npm run dev` desde `frontend/`, en terminales independientes. No es necesario reinstalar las dependencias en cada ejecución, salvo que se hayan modificado o eliminado.

## 9. Ejecución de pruebas automatizadas — Actividad 2

El entorno de pruebas está orientado a verificar las reglas de negocio, la integración entre los componentes del backend y los flujos de usuario de ReservaSmart. Se emplean JUnit y Mockito para pruebas unitarias, Spring Boot Test y MockMvc para integración, y Playwright para pruebas de interfaz. JaCoCo permite consultar la cobertura del backend cuando está configurado.

### 9.1. Preparación del entorno

- Verificar los requisitos de instalación del apartado 2 y disponer de conexión a Internet para la descarga inicial de dependencias y Chromium.
- Detener las instancias normales de la aplicación con `Ctrl + C` si pueden interferir con los puertos de pruebas.
- Comprobar que el entorno de pruebas utiliza una base de datos H2 independiente de la base de datos de uso normal. No ejecutar pruebas que creen o eliminen datos contra la base de datos principal.
- Los comandos siguientes presuponen que las dependencias y las configuraciones de testing ya están incorporadas al proyecto entregado.

### 9.2. Pruebas unitarias y de integración del backend

Abrir una terminal CMD desde la raíz del proyecto y ejecutar:

```cmd
cd backend
mvn clean test
```

Este comando limpia los resultados anteriores, compila el proyecto y ejecuta las pruebas configuradas en la fase `test` de Maven. No es necesario iniciar manualmente el backend para las pruebas que gestionan su propio contexto de Spring Boot.

Para ejecutar el ciclo de verificación completo, incluyendo las pruebas de integración si están configuradas en la fase correspondiente de Maven:

```cmd
mvn clean verify
```

Revisar el resumen de ejecución: `Tests run`, `Failures`, `Errors`, `Skipped` y `BUILD SUCCESS` o `BUILD FAILURE`.

Los reportes se encuentran habitualmente en las siguientes rutas, relativas a `backend/`, según los plugins configurados:

| Reporte | Ubicación |
|---|---|
| Maven Surefire | `target/surefire-reports/` |
| Maven Failsafe (si está configurado) | `target/failsafe-reports/` |
| Cobertura JaCoCo (si está configurado) | `target/site/jacoco/index.html` |

Si se generó el informe HTML de JaCoCo, abrirlo en Windows desde la carpeta `backend/`:

```cmd
start "" "target\site\jacoco\index.html"
```

Conservar los logs y reportes de la ejecución definitiva antes de volver a utilizar `mvn clean`, dado que este comando elimina el directorio `target/`.

### 9.3. Instalar Playwright y Chromium

Abrir otra terminal CMD desde la raíz del proyecto:

```cmd
cd frontend
npm install
npx playwright install chromium
```

Si existe un `package-lock.json` actualizado, se recomienda `npm ci` en lugar de `npm install`.

Para consultar los navegadores instalados:

```cmd
npx playwright install --list
```

### 9.4. Ejecutar las pruebas de interfaz (E2E)

Las pruebas E2E necesitan que el frontend y el backend estén disponibles con una configuración de pruebas aislada. Revisar `playwright.config.js` o `playwright.config.ts`:

- Si `webServer` inicia ambos servicios, no es necesario levantarlos manualmente.
- Si no existe ese arranque automático, iniciar los servicios en terminales independientes con el perfil, los puertos y la base de datos de pruebas definidos en el proyecto. No utilizar la base de datos habitual.

Desde `frontend/`, ejecutar:

```cmd
npx playwright test
```

Para visualizar la ejecución en el navegador:

```cmd
npx playwright test --headed
```

Para utilizar el modo interactivo de diagnóstico (opcional):

```cmd
npx playwright test --ui
```

Para abrir el informe HTML, cuando el reporter HTML esté configurado:

```cmd
npx playwright show-report
```

El informe se genera normalmente en `frontend/playwright-report/` y las evidencias de ejecución, cuando se configuran, en `frontend/test-results/`. Consultar el número de casos aprobados, fallidos y omitidos, así como las capturas y trazas disponibles.

### 9.5. Solución del bloqueo de instalación de Chromium

Si Playwright informa de un bloqueo activo `__dirlock`, comprobar primero que no haya otra instalación de navegadores en curso, incluida una iniciada por el asistente de IA. Solo si el bloqueo es residual y no existe una instalación activa, ejecutar en CMD:

```cmd
rmdir /s /q "%LOCALAPPDATA%\ms-playwright\__dirlock"
npx playwright install chromium
```

Este procedimiento elimina únicamente el directorio de bloqueo de la caché de Playwright. No elimina el código de ReservaSmart.

### 9.6. Evidencias y verificación de resultados

Conservar el resumen de Maven, los reportes de pruebas unitarias y de integración, el informe de Playwright y el de cobertura si se ha generado. Registrar los fallos y las correcciones solicitadas al asistente de IA, y repetir las pruebas afectadas para comprobar los cambios.

La presencia de archivos de pruebas no acredita su ejecución satisfactoria. Los resultados, cantidades de casos y porcentajes de cobertura deben obtenerse de los reportes reales. Conforme a la actividad académica, cualquier creación o modificación del código de pruebas se solicita al asistente de IA.

## 10. Solución de problemas frecuentes

| Problema | Acción recomendada |
|---|---|
| El comando `mvn` no se reconoce. | Verificar la instalación de Maven y su configuración en PATH. |
| Maven utiliza una versión incorrecta de Java. | Revisar JAVA_HOME y la salida de `mvn -version`. |
| PowerShell bloquea la ejecución de `npm.ps1`. | Abrir una terminal CMD o utilizar `npm.cmd` en los comandos de npm. |
| No se encuentra `pom.xml` o `package.json`. | Verificar que la terminal se encuentre en el directorio correspondiente. |
| Vite no se reconoce. | Ejecutar `npm install` dentro del directorio frontend. |
| El frontend no puede conectarse al backend. | Comprobar que el backend esté iniciado y que el puerto coincida con la configuración de comunicación del frontend. |
| El puerto 8080 está ocupado. | Detener la aplicación que utiliza dicho puerto, o solicitar al asistente de IA que ajuste de forma coherente la configuración del proyecto. |
| La aplicación presenta errores de ejecución. | Revisar la salida de ambas terminales y la consola del navegador para identificar el mensaje de error. |

## 11. Alcance académico

ReservaSmart es un prototipo diseñado para ejecución local. No se ha planteado como una plataforma de producción expuesta a Internet. La generación y modificación del código fuente se realiza mediante asistentes de inteligencia artificial, bajo supervisión humana, conforme a las condiciones de la actividad académica.
