# Incheky Android — Coordinación con backend y Angular

Este cliente Android forma parte del sistema Incheky:

- Backend Java/Spring Boot: https://github.com/ZadkielIPN/Incheky (master).
- Frontend Angular: https://github.com/ZadkielIPN/InchekyAngular (master).
- Android: https://github.com/ZadkielIPN/InchekyAndroid (main).

## Fuente de verdad
El backend es autoritativo para endpoints, DTOs, validaciones, reglas de negocio, roles, permisos y autenticación. Android y Angular deben consumir el contrato implementado; no deben definir reglas de autorización ni cálculos financieros autoritativos.

## Cambios que requieren coordinación
Coordina cambios en rutas, métodos, JSON, enums, paginación, status codes, multipart, descargas, login/logout, cookies, sesión, CSRF, CORS, roles y permisos. También coordina cambios en reglas de venta, promociones, puntos e inventario cuando afecten requests o UX.

## Procedimiento
1. Inspecciona controller/DTO/service y pruebas en backend.
2. Inspecciona Retrofit API, modelos, mappers, repositorios, ViewModels y pruebas Android.
3. Inspecciona servicios, modelos, interceptores, guards y pruebas Angular si se afecta un contrato compartido.
4. Documenta comportamiento anterior, nuevo y compatibilidad.
5. Actualiza los repositorios afectados mediante cambios/PRs separados y explícitos.
6. Ejecuta verificaciones disponibles y reporta con precisión qué quedó sin probar.

Las Skills no se comunican ni sincronizan automáticamente. Copilot necesita acceso a los repositorios correspondientes o contexto de los archivos relevantes. No afirmes haber revisado o modificado un cliente si no fue así.

## Autenticación

La arquitectura objetivo aprobada es JWT bearer access tokens validados por Spring Security. El baseline actual puede continuar usando sesión HTTP/JSESSIONID hasta el cutover; verifica la implementación real y OpenAPI antes de cambiar Android.

- Backend es la fuente de verdad para emisión/validación de JWT, claims, refresh, rotación, revocación, roles, permisos, 401/403 y logout.
- Android debe adjuntar Bearer tokens mediante OkHttp solo al host API configurado y proteger refresh credentials con Android Keystore.
- Angular tiene requisitos de navegador distintos: su refresh mechanism debe resolver cookies HttpOnly/Secure, SameSite, CORS, CSRF y posibles dominios/BFF. No copies esa estrategia a Android.
- Mantén login estándar y NFC, usuarios inactivos, roles/permisos y restricciones por sucursal.
- Diseña rollout y rollback para versiones Android instaladas que todavía usen JSESSIONID. No retires compatibilidad antigua antes de tener criterios de adopción explícitos.
- Actualiza los repositorios afectados con cambios separados y consume el OpenAPI generado real.

## Kotlin
El código de aplicación actual es Java; los archivos Gradle usan Kotlin DSL. Son cosas distintas. La adopción de Kotlin se plantea como gradual y opcional. No hacer una reescritura ni mezclarla con migraciones de arquitectura, UI o seguridad. Seguir la Skill kotlin-adoption-roadmap.

## OpenAPI
El backend es la fuente de verdad. Su workflow [OpenAPI contract](https://github.com/ZadkielIPN/Incheky/actions/workflows/openapi-contract.yml) genera el documento desde la revisión backend y lo valida antes de publicar el artefacto `incheky-openapi-<commit-sha>`. Descarga el artefacto de una ejecución exitosa para revisar rutas, parámetros, esquemas JSON y respuestas antes de modificar Retrofit APIs, DTOs, modelos o mappers.

La salida actual es un artefacto generado por ejecución, no todavía un archivo estático versionado ni una comparación automática de breaking changes. No inventar endpoints ni mantener una especificación manual divergente. Los cambios incompatibles requieren revisión explícita y pruebas en backend y clientes.


## Roadmap por fases y flujo de entrega

El roadmap completo está en docs/roadmap/PLAN-MAESTRO-INCH​​EKY.md. Las copias de los tres repositorios deben mantenerse idénticas. Todas las fases están pendientes de auditoría hasta contrastarlas con el código.

Usa los tres prompts reutilizables de .github/prompts/:
- /planificar-fase: Plan mode, inspección y propuesta de una fase; no cambia archivos.
- /implementar-fase: Agent mode, implementa únicamente el plan aprobado.
- /auditar-fase: revisión de solo lectura antes de integrar.

No crear un prompt por fase. El identificador y alcance se toman del roadmap.

### Ramas, CI y despliegue

- Backend y Angular: ramas feature y PR hacia master. Android: rama feature y PR hacia main.
- CI de backend y Angular valida pushes a ramas de trabajo y Pull Requests; esas validaciones no despliegan.
- Azure App Service y Azure Static Web Apps solo reciben despliegues automáticos después de un push a master tras el merge.
- Los cambios solo de documentación, Skills, instrucciones o prompts se excluyen de workflows de despliegue. No se excluyen de la validación de PR.
- No deshabilitar Actions por fase ni ejecutar despliegues desde ramas feature.
- Agrupar cambios de fase en un commit coherente por repositorio, no un commit por archivo.
