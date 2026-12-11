---
name: incheky-api-contract
description: Change or review Incheky Android API integrations and coordinate request/response, pagination, uploads, errors and authentication contracts with backend and Angular.
---

# Incheky API Contract — Android

## Source of truth
- Backend repository: `ZadkielIPN/Incheky`.
- Angular repository: `ZadkielIPN/InchekyAngular`.
- Android repository: `ZadkielIPN/InchekyAndroid`.
- Backend controllers, DTOs, validation, authorization and runtime behavior are authoritative. Use Springdoc `/v3/api-docs` when available to inspect the generated OpenAPI contract.
- Do not treat a copied Android guide, TypeScript interface or hand-written Retrofit declaration as the authoritative contract.

## Required comparison
For every API change, verify:
1. HTTP method and complete path including `/api` prefix.
2. Path/query parameters, defaults and pagination base.
3. Request DTO fields, nullability, enum values and validation.
4. Response body, content type, status codes and error shape.
5. Multipart part names, file constraints and response behavior.
6. Authentication requirements, JWT Bearer header, refresh lifecycle, legacy-session rollout behavior and role authorization.
7. Existing consumers in both Angular and Android.

## Authentication target and compatibility
- The approved target is Spring Security with JWT bearer access tokens. Verify the backend implementation and generated OpenAPI; the existing app may still be on JSESSIONID until coordinated rollout.
- Do not invent token endpoints or DTOs. Preserve standard/NFC login, registration, current-user and logout semantics unless the backend contract changes them.
- Use Authorization: Bearer only for the configured backend origin. Keep access tokens in memory where practical; protect refresh credentials with Android Keystore-backed storage, never plaintext SharedPreferences.
- Coordinate refresh rotation, concurrency, reuse detection, revocation, logout, inactive-user behavior and 401/403 semantics with backend.
- Keep installed-client compatibility and rollback explicit before removing the legacy cookie path.

## Android implementation
- Keep endpoint declarations in the existing Retrofit API interfaces and orchestration in repositories.
- Use typed request/response models. Match Gson field names and null handling exactly.
- Keep page indexes and metadata consistent with the backend; do not infer response shape from UI.
- Preserve multipart keys and let the HTTP library construct boundaries.
- Distinguish unauthenticated (401), forbidden (403), missing (404), validation (400/422 as implemented), network and server errors.
- Do not make protected calls public or hide errors to make the UI appear successful.

## Cross-client coordination
- A contract change may require coordinated commits in all affected repositories, but each repository is changed independently.
- If a repository cannot be inspected, report it as unverified and list the exact impacted files/contracts to review.
- Never claim Angular or backend was updated unless the corresponding repository was actually changed.
- Update the API documentation and tests alongside implementation.
- Frontend role filtering is not authorization; backend authorization remains mandatory.

## Completion report
Include old/new contract, clients inspected, files changed in each repository, compatibility risks and actual test results.
