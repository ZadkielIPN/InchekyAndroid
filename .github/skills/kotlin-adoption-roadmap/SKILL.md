---
name: kotlin-adoption-roadmap
description: Assess and plan a gradual, low-risk adoption of Kotlin in InchekyAndroid without forcing a rewrite or changing architecture and authentication simultaneously.
---

# Kotlin Adoption Roadmap

## Current decision
The application source is currently Java. The Gradle build scripts use Kotlin DSL (.gradle.kts), which is independent of the language used by app source files. Do not describe the app as Kotlin-based until actual Kotlin source files and plugin configuration exist.

## Recommendation
Kotlin is a reasonable long-term direction for Android development, but a full rewrite is not recommended. Keep the existing Java app working and consider incremental Kotlin adoption only when the build toolchain is verified and the user approves.

## Stage 0 — Baseline and compatibility audit
Before enabling Kotlin, record:
- Android Gradle Plugin and Gradle Wrapper versions.
- JDK used by Gradle and Java source/target compatibility.
- Version catalog and plugin declarations.
- minSdk/targetSdk/compileSdk.
- Existing Java packages, tests, annotation processors (including Lombok), ViewModels and Retrofit integration.
Do not guess compatibility from current latest versions. Verify official compatibility requirements for the exact versions in use.

## Stage 1 — Build-only enablement
Only after approval, add a compatible Kotlin Gradle plugin and Kotlin Android support using versions compatible with the installed AGP/Gradle/JDK. Keep Java compilation and existing dependencies intact. Do not change app architecture, UI toolkit, networking, navigation or authentication in this stage. Build debug and release variants.

## Stage 2 — Small interoperability pilot
Convert one isolated, low-risk class only after identifying Lombok/annotation-processing implications and Java↔Kotlin interop requirements. Prefer a small model, mapper or utility with tests; do not start with session management, Retrofit configuration, MainActivity or complex screens. Verify behavior and build.

## Stage 3 — Incremental adoption
New code may use Kotlin where it improves clarity and team capability. Migrate existing classes only when touched for a justified feature/refactor. Preserve package names, public APIs, serialized JSON field names, navigation IDs and behavior. Avoid mass conversion.

## Stage 4 — Optional architecture evolution
Evaluate coroutines, Flow, modern lifecycle APIs or Compose separately. None is a prerequisite for Kotlin adoption. Introduce each only as a separate, measured decision with tests and a rollback path.

## Explicit non-goals
- No full Java-to-Kotlin rewrite.
- No simultaneous migration to Compose, MVVM redesign, Clean Architecture, Hilt, Room or a new networking stack.
- No Spring Security/JWT migration as part of Kotlin work.
- No changes to backend API contracts or production configuration.

## Exit criteria per stage
A stage is complete only when the project builds for required variants, relevant tests pass, existing login/session and API flows remain compatible, and the diff contains no unrelated changes. Report commands and results; never claim verification that was not performed.
