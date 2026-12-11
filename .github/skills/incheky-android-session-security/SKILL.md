---
name: incheky-android-session-security
description: Review or change Incheky Android login, logout, JSESSIONID persistence, session restoration, HTTP security errors or future Spring Security compatibility.
---

# Incheky Android Session and Security

## Current baseline to verify
- Android currently documents cookie-based HTTP session authentication using OkHttp and `SessionCookieJar`.
- The session cookie is `JSESSIONID`; the app persists it in private SharedPreferences.
- Session restoration calls the backend current-user endpoint. A locally stored cookie or user display model is not proof of a valid server session.
- Verify current implementation before relying on these statements.

## Rules
- Preserve current login, registration, current-user, logout and NFC flows where applicable.
- Never store passwords, bearer tokens or session IDs in application preferences.
- Do not log cookies, passwords, authorization headers or session identifiers.
- Use HTTPS in production; do not relax network security configuration to work around certificate or connectivity problems.
- Clear local session state on logout and handle server-side invalidation. Treat 401 as unauthenticated and 403 as authenticated-but-forbidden unless backend behavior establishes otherwise.
- Do not trust role values supplied by local storage or UI state for authorization.
- Do not introduce JWT, refresh tokens, OAuth2 or stateless authentication unless the backend design explicitly implements them and all affected clients are coordinated.

## Future Spring Security migration
Before adapting Android, inspect the implemented Spring Security filter chain, session policy, cookie attributes, CSRF requirements, CORS, login/logout endpoints, current-user response and 401/403 behavior.
- Determine whether CSRF applies to the Android client and what token exchange the backend actually requires; never guess.
- Preserve cookie persistence if the approved backend contract remains session-based.
- If the backend deliberately changes the auth protocol, document the new contract and coordinate backend, Angular and Android changes in separate scoped changes.
- Test login, session restoration, expiration, logout, anonymous requests and forbidden operations against an isolated environment.

## Testing
Test cookie persistence and clearing, invalid/expired sessions, 401/403 handling and existing login variants. Do not disable production security or use production credentials in tests.
