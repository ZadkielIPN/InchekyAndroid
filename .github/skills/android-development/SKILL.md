---
name: android-development
description: Implement or review Incheky Android features, UI, Java/Kotlin code, ViewModels, repositories, navigation, resources and Gradle configuration.
---

# Incheky Android Development

## Reconnaissance
- Read `GUIA_DESARROLLO.md`, root Copilot instructions and the relevant source, XML, navigation, resource and Gradle files.
- Trace UI → ViewModel → Repository → Retrofit API before changing behavior.
- Verify installed SDK, AGP, Gradle, JDK, dependency versions and current language from the actual project files.

## Current architecture
- The application source is Java. Gradle build scripts use Kotlin DSL; this does not mean the app has been migrated to Kotlin.
- Preserve the existing Activity/Fragment, Navigation, View Binding, ViewModel/LiveData, Repository, Retrofit/OkHttp and Gson architecture unless a scoped design decision approves a change.
- Keep networking and business orchestration out of Fragments. Avoid blocking the main thread and lifecycle leaks.
- Reuse existing models, API interfaces, mappers and resource patterns. Avoid duplicate abstractions.

## Java/Kotlin policy
- Maintain existing Java classes by default.
- Kotlin adoption may be incremental, but requires explicit scope. Do not mass-convert Java or enable plugins as incidental cleanup.
- Before enabling Kotlin, verify compatible AGP/Gradle/JDK/Kotlin versions and build configuration.
- For approved Kotlin additions, keep Java interoperability, Gson serialization names, nullability, constructors and public API behavior stable.
- Do not combine language migration with authentication or API contract changes.

## UI and resources
- Follow existing XML layouts, View Binding, Material components, navigation graph and accessibility conventions.
- Preserve responsive behavior, strings/resources, content descriptions, keyboard behavior and loading/error states.
- Do not introduce Jetpack Compose or a new UI framework without a separate approved migration plan.

## Data and networking
- Reuse Retrofit, Gson, OkHttp, repositories and existing API interfaces.
- Keep API paths and DTOs aligned with backend source code and generated OpenAPI.
- The approved target authentication is JWT Bearer. Do not replace the existing cookie jar or change API calls until the backend contract and rollout explicitly enable the migration.
- After cutover, attach access tokens through an OkHttp interceptor only to the configured backend origin. Keep access tokens in memory where practical and use Android Keystore-backed protected storage for refresh credentials.
- Implement single-flight refresh and bounded retry for 401 only; do not refresh on 403. Never log tokens or Authorization headers.
- Keep file upload multipart names and content types identical to the backend contract.
- Handle HTTP errors and network failures explicitly; never swallow errors silently.

## Completion report
List behavior changed, files touched, API compatibility impact, Gradle tasks/tests actually run and any unverified assumptions.
