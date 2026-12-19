# Security & privacy

## Authentication & sessions
- Passwords hashed with **BCrypt**; plaintext is never stored or logged.
- **Access tokens**: short-lived (15 min) HS256 JWTs, verified on every request;
  the authenticated user id is taken only from the validated token.
- **Refresh tokens**: opaque 256-bit random values delivered in an **HttpOnly**,
  SameSite cookie scoped to `/api/v1/auth`. Only their SHA-256 hash is stored.
  Refresh **rotates** the token; re-use of a revoked token revokes the whole family.
- Login/registration return generic errors that do not reveal whether an email exists.

## Authorisation & data isolation
- Every user-owned query is scoped by the authenticated user id — never a
  client-supplied id.
- Items can only be attached to collections/tags owned by the same user.
- Cross-user access is covered by an integration test
  (`AuthItemFlowIT.usersCannotSeeEachOthersItems`).

## URL-fetching (SSRF) defence
- Only `http`/`https` schemes; `localhost`, `*.local`, `*.internal` rejected.
- DNS is resolved and every resolved address is checked; loopback, private
  (RFC1918), link-local, CGNAT (100.64/10), IPv6 ULA and multicast are blocked.
- Redirects are followed manually and **re-validated on every hop**; redirect count,
  response size and timeouts are bounded.
- Fetched HTML is parsed as **data** (Jsoup), never executed or rendered as trusted UI.
- *Known gap:* the connection is made by hostname after validation (small DNS-rebinding
  TOCTOU window); pinning the validated IP is a planned hardening step.

## Transport, CORS, errors
- Stateless API; CSRF disabled because the only cookie (refresh) is SameSite-scoped to
  the auth path and all other auth uses Bearer headers.
- CORS is an explicit allowlist (`CORS_ALLOWED_ORIGINS`), credentials enabled.
- A global exception handler returns a safe envelope; stack traces and internal
  details are never sent to clients. Each request carries a correlation id in logs.

## Secrets
- All secrets come from environment variables / a git-ignored `.env`.
- `.gitignore` excludes `.env*` (except `.env.example`), keys and PEM files.
- Passwords, tokens and authorisation codes are never logged.
