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
El baseline documentado es sesión HTTP con JSESSIONID, persistida por el cliente Android en SessionCookieJar/OkHttp. Verifica código y backend vigentes antes de cambiarlo. Spring Security está planeado, no implementado por el mero hecho de estar documentado. No infieras JWT ni stateless auth. Una migración debe definir explícitamente sesiones, CSRF, cookies, CORS, expiración, login/logout y respuestas 401/403 para ambos clientes.

## Kotlin
El código de aplicación actual es Java; los archivos Gradle usan Kotlin DSL. Son cosas distintas. La adopción de Kotlin se plantea como gradual y opcional. No hacer una reescritura ni mezclarla con migraciones de arquitectura, UI o seguridad. Seguir la Skill kotlin-adoption-roadmap.

## OpenAPI
El backend es la fuente de verdad. Su workflow [OpenAPI contract](https://github.com/ZadkielIPN/Incheky/actions/workflows/openapi-contract.yml) genera el documento desde la revisión backend y lo valida antes de publicar el artefacto `incheky-openapi-<commit-sha>`. Descarga el artefacto de una ejecución exitosa para revisar rutas, parámetros, esquemas JSON y respuestas antes de modificar Retrofit APIs, DTOs, modelos o mappers.

La salida actual es un artefacto generado por ejecución, no todavía un archivo estático versionado ni una comparación automática de breaking changes. No inventar endpoints ni mantener una especificación manual divergente. Los cambios incompatibles requieren revisión explícita y pruebas en backend y clientes.
