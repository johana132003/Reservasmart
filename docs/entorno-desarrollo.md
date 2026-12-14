# Entorno de desarrollo y compatibilidad


**Equipo:** Windows 11, 64 bits (amd64).

**Estado:** inspeccion de herramientas y compatibilidad documental; no se ha creado codigo de aplicacion.

## Herramientas instaladas

| Herramienta | Version observada | Resultado |
| --- | --- | --- |
| Java JDK | 25.0.2 LTS, Oracle HotSpot 64-bit | Compatible con las lineas Spring Boot 4.0 y 4.2 consultadas. |
| Apache Maven | 3.9.16 | Supera el minimo documentado por Spring Boot (3.6.3). |
| Node.js | 24.15.0 | Cumple los requisitos de Vite, Vitest y Playwright consultados. |
| npm | 11.12.1 | Gestor disponible para instalar y fijar dependencias frontend. |
| Git | 2.47.1.windows.2 | Disponible; el repositorio aun no tiene commits. |

Las versiones son el resultado real de `java -version`, `mvn -version`, `node --version`, `npm --version` y `git --version` ejecutados en esta maquina. Maven reporto Java 25.0.2 y Windows 11 amd64.

## Versiones estables consultadas

Versiones exactas observadas en la documentacion oficial o en los registros oficiales de paquetes a la fecha indicada. Antes de crear manifests se volveran a comprobar y fijar en archivos de bloqueo.

| Componente | Version consultada | Compatibilidad y observaciones |
| --- | --- | --- |
| Spring Boot, linea solicitada | 4.0.10 | Java 17-27; Maven 3.6.3 o posterior. Compatible con JDK 25 y Maven 3.9.16. Soporte OSS indicado hasta 2026-12. |
| Spring Boot, alternativa actual | 4.2.0 | Version estable actual en el sitio Spring consultado; Java 17-27 y Maven 3.6.3 o posterior. La linea 4.2.x tiene soporte OSS indicado hasta 2027-12. |
| Spring Framework | 7.0.11 en Boot 4.0.10; 7.1.0 en Boot 4.2.0 | Versiones requeridas/gestionadas por cada linea de Spring Boot. |
| Springdoc OpenAPI | 3.0.3 candidato para Boot 4.0.x; 3.3.0 para Boot 4.2.x | La matriz oficial del proyecto mapea 3.0.x a Boot 4.0.x y 3.2.1-3.3.x a Boot 4.2.x. No se debe mezclar una linea fuera de esa matriz. |
| React | 19.3.1 | Ultima version estable publicada en el registro npm consultado; coincide con la linea React 19 indicada por el proyecto. |
| Vite | 8.4.3 | Version estable publicada; requiere Node `^20.19.0 || >=22.12.0`. Node 24.15.0 cumple. |
| React Router | 8.5.4 | Version estable publicada; requiere Node `>=22.22.0`. Node 24.15.0 cumple. Confirmar que esta linea satisface el criterio academico antes de fijarla. |
| Bootstrap | 5.3.9 | Version estable publicada y documentada oficialmente. |
| Vitest | 5.1.2 | Peer dependency admite Vite 8; requiere Node `^22.12.0 || ^24.0.0 || >=26.0.0`. Node 24.15.0 cumple. |
| React Testing Library | 16.3.3 | Peer dependencies admiten React y React DOM 18 o 19; Node minimo 18. |
| Playwright Test | 1.66.0 | Node minimo del paquete: 20; la documentacion oficial incluye Node 24 y Windows 11+. |
| JaCoCo | 0.8.16 | Version estable mas reciente consultada; soporta oficialmente Java 27 y por tanto Java 25. No usar la version 0.8.17 de snapshot. |

## Dependencias backend gestionadas

Spring Boot administra versiones coherentes mediante su BOM. Se recomienda no fijar versiones individuales de estos componentes si la version esta incluida en el BOM seleccionado.

| Dependencia | Boot 4.0.10 | Boot 4.2.0 |
| --- | --- | --- |
| Hibernate ORM | 7.2.25.Final | 7.4.15.Final |
| H2 | 2.4.240 | 2.5.252 |
| Flyway Core | 11.14.1 | 12.11.0 |
| Spring Data JPA | 4.0.9 | 4.2.0 |
| JUnit Jupiter | 6.0.3 | 6.1.3 |
| Mockito Core | 5.20.0 | 5.24.0 |

Spring Boot 4 puede reorganizar sus starters. Al generar el proyecto se debe utilizar la documentacion de la linea elegida y verificar dependencias efectivas con Maven; esta tabla no sustituye una compilacion.

## Evaluacion y decisiones por aprobar

- **Base tecnica compatible:** JDK 25.0.2 y Maven 3.9.16 satisfacen requisitos oficiales de Boot 4.0.10 y Boot 4.2.0. JaCoCo 0.8.16 soporta oficialmente Java 25.
- **Compatibilidad frontend:** Node 24.15.0 cumple minimos publicados por Vite 8.4.3, Vitest 5.1.2 y Playwright Test 1.66.0. Tambien cumple React Router 8.5.4.
- **Conflicto de ciclo de soporte:** Boot 4.0.x sigue siendo la linea declarada para el curso y su soporte OSS termina en 2026-12. Como el proyecto parte el 2026-12-14, se recomienda adoptar Boot 4.2.0 con springdoc 3.3.0 para mantener un margen de soporte mayor. Esto cambia la linea inicialmente propuesta y requiere aprobacion del usuario.
- **Si se conserva Boot 4.0.x:** fijar Boot 4.0.10 y springdoc de la linea 3.0.x; springdoc 3.0.3 es un candidato estable publicado y construido con Boot 4.0.5. Volver a consultar la ultima correccion de 3.0.x antes de crear el backend.
- **Persistencia H2:** usar H2 en archivo para conservar datos entre ejecuciones locales; excluir archivos de datos del repositorio y aplicar cambios de esquema con Flyway.
- **Maven Wrapper:** incorporarlo al iniciar el backend para fijar la version de Maven del proyecto y permitir builds reproducibles, independientemente de Maven instalado globalmente.

## Justificacion de tecnologias

- **Java y Spring Boot:** plataforma backend madura, autoconfiguracion, API REST y soporte de Spring para separar controladores, servicios y persistencia.
- **Spring Data JPA e Hibernate:** persistencia relacional mediante entidades y repositorios; permitir aplicar reglas de integridad en servicios y base de datos.
- **H2 en archivo y Flyway:** base local simple para el alcance academico y migraciones de esquema versionadas y reproducibles.
- **React, Vite y React Router:** interfaz de cliente de una sola pagina, desarrollo/build modernos y navegacion declarativa.
- **Bootstrap:** componentes y estilos responsive estandarizados para acelerar una interfaz consistente.
- **Springdoc/OpenAPI:** documentacion navegable del contrato REST

## Fuentes oficiales consultadas

- [Spring Boot: tabla de soporte](https://spring.io/projects/spring-boot#support)
- [Spring Boot 4.0: requisitos del sistema](https://docs.spring.io/spring-boot/4.0/system-requirements.html)
- [Spring Boot 4.0: versiones gestionadas](https://docs.spring.io/spring-boot/4.0/appendix/dependency-versions/coordinates.html)
- [Spring Boot 4.2: requisitos del sistema](https://docs.spring.io/spring-boot/4.2/system-requirements.html)
- [Spring Boot 4.2: versiones gestionadas](https://docs.spring.io/spring-boot/4.2/appendix/dependency-versions/coordinates.html)
- [Springdoc: documentacion y matriz de compatibilidad](https://springdoc.org/)
- [Springdoc 3.0.3: release oficial](https://github.com/springdoc/springdoc-openapi/releases/tag/v3.0.3)
- [Springdoc 3.3.0: release oficial](https://github.com/springdoc/springdoc-openapi/releases/tag/v3.3.0)
- [Node.js: calendario de versiones](https://nodejs.org/en/about/previous-releases)
- [Vite: guia y requisitos de Node](https://vite.dev/guide/)
- [Vite: versiones soportadas](https://vite.dev/releases)
- [React: versiones](https://react.dev/versions)
- [React Router: instalacion](https://reactrouter.com/start/library/installation)
- [Bootstrap 5.3: introduccion](https://getbootstrap.com/docs/5.3/getting-started/introduction/)
- [Vitest: requisitos e instalacion](https://vitest.dev/guide/)
- [Registro npm oficial: Vite](https://registry.npmjs.org/vite/latest), [React](https://registry.npmjs.org/react/latest), [React Router](https://registry.npmjs.org/react-router/latest), [Bootstrap](https://registry.npmjs.org/bootstrap/latest), [Vitest](https://registry.npmjs.org/vitest/latest), [React Testing Library](https://registry.npmjs.org/@testing-library%2Freact/latest) y [Playwright Test](https://registry.npmjs.org/@playwright%2Ftest/latest).