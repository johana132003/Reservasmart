# Plan de desarrollo de ReservaSmart

El 14 de diciembre de 2026 el usuario aprobó la arquitectura y autorizó el backend completo (fases 3 y 4). Después autorizó el frontend (fase 5) sin pruebas automatizadas.

| Fase | Alcance y criterio de salida | Estado |
| --- | --- | --- |
| 0. Preparación | Repositorio, reglas de trabajo, exclusiones y [entorno verificado](entorno-desarrollo.md). | Aprobada |
| 1. Requisitos | [Requisitos y criterios](requisitos.md) aprobados y vinculados a la [matriz de trazabilidad](matriz-trazabilidad.md). | Aprobada |
| 2. Arquitectura | [Estructura, capas, datos, concurrencia, API y navegación](arquitectura.md). | Aprobada |
| 3. Backend base | Maven Wrapper, monolito, migraciones y persistencia tras reiniciar. | Implementada y verificada localmente |
| 4. Reglas y API | RF-01 a RF-08 y OpenAPI. Verificaciones HTTP sobre H2 aislada, incluidos límites y concurrencia. | Implementada, pendiente de revisión |
| 5. Frontend | Dependencias bloqueadas, cuatro vistas conectadas a la API, compilación y revisión visual en Chrome. | Implementada, pendiente de revisión |
| 6. Integración y E2E | Ejecutar Playwright para altas, conflictos, cancelación y reutilización. Revisar diseño responsivo, errores, carga, tiempos locales y cobertura real. | Sin autorizar |
| 7. CI y cierre | Preparar GitHub Actions, reproducir la instalación y completar instrucciones, informes y matriz con resultados observados. | Sin autorizar |

## Próximo hito

La fase 5 incluye la conexión al servidor real y verificaciones manuales. La fase 6 requiere autorización explícita según [AGENTS.md](../AGENTS.md).
