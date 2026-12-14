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

## 9. Solución de problemas frecuentes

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

## 10. Alcance académico

ReservaSmart es un prototipo diseñado para ejecución local. No se ha planteado como una plataforma de producción expuesta a Internet. La generación y modificación del código fuente se realiza mediante asistentes de inteligencia artificial, bajo supervisión humana, conforme a las condiciones de la actividad académica.
