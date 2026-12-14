# Instrucciones permanentes de ReservaSmart

## Alcance y flujo de trabajo

- El código fuente del proyecto debe ser generado o modificado por Codex; el usuario no programa manualmente.
- Trabaja por fases y no comiences la fase siguiente sin aprobación explícita del usuario.
- Antes de implementar una fase, analiza sus requisitos funcionales y técnicos y documenta las decisiones.
- No generes backend ni frontend hasta que el usuario apruebe esa fase.
- Actualiza `docs/bitacora-ia.md` al finalizar cada interaccion de trabajo y conserva resultados reales, sin inventar evidencia ni métricas.
- Mantén `docs/matriz-trazabilidad.md` enlazando requisitos, funcionalidades y pruebas; marca como pendientes las pruebas aún no ejecutadas.

## Arquitectura y calidad

- Usa arquitectura cliente-servidor: backend monolítico Spring Boot organizado por capas y frontend React separado.
- Aplica SOLID cuando aporte claridad; evita abstracciones y complejidad innecesarias.
- Evita reservas superpuestas para el mismo espacio y verifica las reglas de concurrencia y límites temporales mediante pruebas.
- Ejecuta pruebas relevantes después de cada implementación significativa. No alteres pruebas para ocultar defectos.
- No declares una prueba o validación exitosa sin haberla ejecutado y observado su resultado.

## Dependencias y seguridad

- Antes de fijar versiones, consulta documentación o registros oficiales y vuelve a comprobar compatibilidad en el momento de implementarlas.
- Usa versiones estables y mantenidas; no uses versiones experimentales, previews ni `SNAPSHOT`.
- No incluyas datos personales, secretos ni credenciales reales. Usa datos de prueba sintéticos.
- Mantén fuera del repositorio credenciales, configuraciones locales, bases de datos persistentes y material académico privado mediante `.gitignore`.
- Conserva archivos y cambios preexistentes; no elimines información sin autorización.

## Colaboracion y entregas

- Documenta decisiones técnicas y su justificación en `docs/`.
- No publiques, despliegues externamente ni hagas `git push` sin autorización explícita.
- Al terminar cada interacción, informa archivos creados o modificados, comandos ejecutados, resultados reales y pendientes.