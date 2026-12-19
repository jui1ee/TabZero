# TabZero

**Everything worth remembering, in one place.**

TabZero is a private, personal "internet memory": save a URL from the web app, and
TabZero stores the original source, enriches it with best-effort metadata in the
background, and makes it easy to organise (collections, tags, notes) and find again
(full-text search) — without ever requiring AI.

This repository currently implements **Release 0 + Release 1** of the product
specification in [`PRODUCT.md`](./PRODUCT.md): a secure Spring Boot backend and a
React web application. The Chrome extension, Android app, provider integrations and
AI features are planned for later releases.

---

## Features (implemented)

- **Accounts & auth** — email/password registration & login, BCrypt hashing,
  short-lived JWT access tokens, rotating refresh tokens in an HttpOnly cookie,
  logout/revocation.
- **Universal save** — save any http/https URL; conservative URL normalisation and
  per-user duplicate detection; the original URL is kept even if enrichment fails.
- **Background metadata extraction** — a PostgreSQL-backed job queue fetches each
  page (title, description, Open Graph, site name, thumbnail) with SSRF protection,
  bounded retries and backoff.
- **Library** — inbox, item detail, edit title/description/note, reading status,
  star, archive, soft-delete.
- **Collections & tags** — create/rename/delete; add items to many collections;
  case-insensitive per-user tag names.
- **Search** — PostgreSQL full-text search with filters (status, source, tag,
  collection, starred/archived, date range) and relevance/newest/oldest/title sorting.
- **Private by default** — every record is scoped to the authenticated user, derived
  only from the validated token.

See [`PRODUCT.md`](./PRODUCT.md) for the full roadmap and acceptance criteria.

---

## Technology stack

| Layer     | Choice |
|-----------|--------|
| Backend   | Java 17, Spring Boot 4, Spring Web MVC, Spring Security, Spring Data JPA/Hibernate, Flyway, Jsoup |
| Database  | PostgreSQL (full-text search; PostgreSQL-backed job queue) |
| Frontend  | React 18, TypeScript, Vite, React Router |
| Auth      | JWT access tokens + rotating refresh tokens (custom, in-backend) |
| Tests     | JUnit 5, AssertJ, Mockito, Testcontainers |
| CI        | GitHub Actions |

> **Note on Java version:** the product spec targets Java 21; this build currently
> compiles and runs on **Java 17** (fully supported by Spring Boot 4). Bumping to 21
> is a one-line change in `backend/pom.xml`.

---

## Repository layout

```
TabZero/
├── backend/          # Spring Boot API (modular monolith)
├── frontend/         # React + TypeScript web app
├── infra/            # docker-compose for local Postgres + backend
├── docs/             # architecture, schema, API, security, decisions (ADRs)
├── .github/workflows # CI
└── PRODUCT.md        # full product specification
```

The backend is a **modular monolith**; each domain (`auth`, `user`, `item`,
`content`, `collection`, `tag`, `search`, `processing`, `common`) owns its
controllers, services, repositories and entities. See [docs/architecture.md](./docs/architecture.md).

---

## Local setup

### Prerequisites
- JDK 17+
- Node 20+
- A PostgreSQL database — either local (Docker) or a free cloud instance (e.g. Neon)

### 1. Backend

```bash
cd backend
cp .env.example .env     # then fill in DB_URL / DB_USERNAME / DB_PASSWORD / JWT_SECRET
./mvnw spring-boot:run   # starts on http://localhost:8080, runs Flyway migrations
```

`.env` is git-ignored and loaded automatically (`spring.config.import`). In hosted
environments, inject the same keys as real environment variables instead.

**Prefer Docker for the database?**

```bash
docker compose -f infra/docker-compose.yml up --build   # Postgres + backend
```

### 2. Frontend

```bash
cd frontend
npm install
npm run dev              # http://localhost:5173, proxies /api to the backend
```

Open http://localhost:5173, create an account, and start saving links.

---

## Environment variables

| Variable | Description |
|----------|-------------|
| `DB_URL` | JDBC URL of the PostgreSQL database (use Neon's **direct** endpoint) |
| `DB_USERNAME` / `DB_PASSWORD` | Database credentials |
| `JWT_SECRET` | HMAC signing secret for access tokens (≥ 32 bytes) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed browser origins |
| `COOKIE_SECURE` | `true` over HTTPS (sets the refresh cookie's Secure flag) |
| `COOKIE_SAME_SITE` | `Lax` (same-origin / dev proxy) or `None` (cross-site; forces Secure) |
| `COOKIE_DOMAIN` | Optional cookie domain; blank = host-only |
| `PORT` | HTTP port (default 8080; Render injects this automatically) |

The web app reads one build-time variable, `VITE_API_BASE_URL`: leave it empty for
local dev (the dev server proxies `/api`); set it to the backend origin in production.

Full list and placeholders: [`backend/.env.example`](./backend/.env.example).

---

## Tests

```bash
cd backend
./mvnw verify            # unit tests always; integration tests when Docker is available
```

Integration tests use **Testcontainers** and are automatically skipped when Docker is
not reachable (so they pass locally without Docker and run in CI). Frontend:

```bash
cd frontend && npm run build   # type-check + production build
```

---

## Deployment

A free-tier-friendly target (see [`PRODUCT.md` §14](./PRODUCT.md)): **Neon** database,
**Render** backend, **Cloudflare Pages** frontend. The frontend and backend live on
different domains, so this is a cross-site setup.

**1. Database (Neon).** Use the **direct** (non-pooled) connection string for
`DB_URL`/`DB_USERNAME`/`DB_PASSWORD`. Flyway applies the schema on first boot.

**2. Backend (Render).** A blueprint is included at [`render.yaml`](./render.yaml):
in Render, *New + → Blueprint* → connect this repo. Fill in the `sync: false` secrets
(DB + `CORS_ALLOWED_ORIGINS` = your Pages URL); `JWT_SECRET` is generated once, and
`COOKIE_SECURE=true` / `COOKIE_SAME_SITE=None` are preset for cross-site cookies. The
health check path is `/actuator/health`. You get e.g. `https://tabzero-api.onrender.com`.

**3. Frontend (Cloudflare Pages).** Connect the repo → root directory `frontend`,
build command `npm run build`, output `dist`, and set build variable
`VITE_API_BASE_URL` to the Render URL. SPA deep links are handled by
[`frontend/public/_redirects`](./frontend/public/_redirects). You get e.g.
`https://tabzero.pages.dev` — put that in the backend's `CORS_ALLOWED_ORIGINS`.

**4. Verify.** Open the Pages URL, register, save a link, confirm it processes and
search works.

> Free tiers sleep when idle: the first request after inactivity (and the first DB hit)
> can take 30–60s. Fine for a demo; not a production SLA.

---

## Security & privacy highlights

- Passwords hashed with BCrypt; refresh tokens stored only as SHA-256 hashes.
- User identity is always derived from the validated token, never from client input.
- The URL fetcher blocks loopback/private/link-local destinations (SSRF) and
  re-validates every redirect; fetched HTML is parsed as data, never executed.
- Secrets live in environment variables / `.env` (git-ignored), never in the repo.

Details: [docs/security.md](./docs/security.md).

---

## Known limitations

- Java 17 instead of the spec's Java 21 (see note above).
- Metadata extraction is best-effort and HTML-only for now (no YouTube/GitHub/Reddit
  API enrichment yet).
- No OAuth, email verification, password reset, AI, Chrome extension or Android app
  yet — these are later releases in `PRODUCT.md`.
- SSRF DNS validation does not yet pin the resolved IP for the actual connection
  (small TOCTOU window); documented for a future hardening pass.

## Roadmap

Release 2 (capture everywhere: Chrome extension, Android share), Release 3 (AI
summaries/tags), Release 4 (OAuth, password reset, export, public beta). See
[`PRODUCT.md` §16](./PRODUCT.md).
