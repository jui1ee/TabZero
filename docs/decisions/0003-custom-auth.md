# 0003 — Custom in-backend JWT auth over a managed auth provider

**Status:** Accepted

**Context.** The product must support email/password now and OAuth later, across web,
browser extension and mobile, on free-tier hosting, while keeping user data isolated.

**Decision.** Implement authentication in the backend with Spring Security:
short-lived HS256 JWT access tokens plus opaque, rotating refresh tokens stored as
SHA-256 hashes. Web clients receive the refresh token in an HttpOnly cookie; the access
token is a Bearer header.

**Consequences.** No external auth dependency or cost; full control over sessions,
rotation and revocation. We own the security-sensitive code and must test it carefully
(covered by unit and integration tests). OAuth providers (Google, GitHub) will plug in
via Spring Security's OAuth2 client in a later release without changing this model.
