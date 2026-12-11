---
name: android-testing
description: Plan and execute focused tests for Incheky Android ViewModels, repositories, API integration, session handling and build verification.
---

# Incheky Android Testing

## Before testing
- Inspect existing test dependencies, source sets, Gradle tasks and current test conventions.
- Keep tests isolated from production APIs, accounts and databases.
- Prefer deterministic unit tests for mappers, validation, ViewModels and repository behavior; use instrumentation tests for Android framework behavior when needed.

## Coverage
- Normal, empty, invalid and failure cases.
- HTTP success, validation errors, 401, 403, 404, network failures and server errors as relevant.
- Session cookie persistence, restoration, clearing and expiration behavior.
- Pagination, request DTO mapping, Gson field names and multipart contract.
- Lifecycle-sensitive loading/error state transitions.

## Execution
- Use the checked-in Gradle Wrapper.
- Run focused unit tests first, then broader unit tests and `assembleDebug` when practical.
- Report exact tasks and outcomes. Do not claim tests/builds passed unless actually run.
- Never weaken production security or change correct tests merely to get a green build.
