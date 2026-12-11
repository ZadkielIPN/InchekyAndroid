---
name: incheky-android-session-security
description: Review or change Incheky Android authentication security, JWT bearer access tokens, refresh-token lifecycle, legacy JSESSIONID migration and Spring Security compatibility.
---

# Incheky Android Authentication Security

## Approved target and current baseline
The approved target is Spring Security with JWT bearer access tokens for protected REST API calls. This is an architectural decision, not proof that the backend migration is implemented.

The historical/current baseline documented in this repository uses cookie-based HTTP session authentication with JSESSIONID, OkHttp and SessionCookieJar. Verify the actual branch and backend contract before every task. Preserve the existing flow until the coordinated backend migration and client rollout are ready.

## Rules
- Preserve standard login, NFC login, registration, current-user and logout flows unless the backend contract explicitly changes them.
- Do not invent token endpoints, DTOs, claims, expiry or refresh rules. Use the backend-generated OpenAPI contract and inspect actual backend code.
- Send access tokens in Authorization: Bearer only to the configured backend origin. Do not attach credentials to arbitrary hosts.
- Keep short-lived access tokens in memory where practical. Store refresh credentials only through a Keystore-backed protected storage design; do not put plaintext bearer/refresh tokens in ordinary SharedPreferences.
- Use a single-flight refresh strategy so parallel 401 responses do not rotate the same refresh token concurrently. Retry a request at most once after successful refresh; never refresh on 403.
- On logout, clear local credentials and invoke the backend's actual refresh-token revocation contract. Handle expired, revoked and reused refresh-token families.
- Keep role data from local storage/UI non-authoritative. The backend must authorize every operation and branch/sucursal scope.
- Use HTTPS in production; do not relax network security configuration or certificate validation.
- Never log passwords, tokens, cookies, Authorization headers, private keys or identifiers that can restore a session.
- Preserve a deliberate compatibility plan for older installed Android releases that still use JSESSIONID. Do not remove the cookie path from the backend until adoption and rollback criteria are satisfied.

## Backend coordination
Before changing Android auth, inspect the implemented Spring Security filter chain, JWT claims/issuer/audience, access-token expiry, refresh rotation/revocation, standard/NFC login, logout/current-user endpoints, 401/403 responses, and any browser-only refresh-cookie/CSRF requirements. Android should not receive or depend on browser-only refresh cookies unless the backend explicitly defines that protocol.

## Testing
Test login variants, token attachment, refresh success/failure, concurrent refresh, expiry, logout/revocation, inactive accounts, 401/403 behavior, offline behavior and backward-compatibility/upgrade paths using isolated test credentials and endpoints.
