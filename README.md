# TabZero

**Everything worth remembering, in one place.**

TabZero is a private, personal "internet memory". Save any link from the web app and
TabZero keeps the original source, enriches it with page metadata in the background,
and lets you organise it (collections, tags, notes) and find it again later with
full-text search. It's a full-stack application: a secure Spring Boot API backed by
PostgreSQL, and a React + TypeScript web app.

---

## Why TabZero

- **Nothing gets lost.** The original URL is saved immediately and kept even if the
  page later changes or a background fetch fails.
- **Saving is effortless.** Paste a link; TabZero fetches the title, description,
  site name and thumbnail for you — no manual tagging required to make it useful.
- **Finding is fast.** Full-text search across titles, descriptions, notes and domains,
  with filters for status, tags, collections, stars and more.
- **It's organised your way.** Group saves into collections, label them with tags,
  add private notes, mark reading status, star and archive.
- **It's private.** Every item is scoped to your account and derived only from your
  validated session — no one else can see your library.

---

## What it does

- **Accounts & auth** — email/password registration and login with BCrypt hashing,
  short-lived JWT access tokens, rotating refresh tokens in an HttpOnly cookie, and
  logout/revocation.
- **Universal save** — save any http/https URL with conservative URL normalisation and
  per-user duplicate detection; the original URL is preserved even if enrichment fails.
- **Background metadata extraction** — a PostgreSQL-backed job queue fetches each page
  (title, description, Open Graph tags, site name, thumbnail) with SSRF protection,
  bounded retries and backoff.
- **Library** — inbox, item detail, edit title/description/note, reading status, star,
  archive and soft-delete.
- **Collections & tags** — create, rename and delete; add items to multiple
  collections; case-insensitive per-user tag names.
- **Search** — PostgreSQL full-text search with filters (status, source, tag,
  collection, starred/archived, date range) and relevance / newest / oldest / title
  sorting.

---

## Technology stack

| Layer     | Choice |
|-----------|--------|
| Backend   | Java 17, Spring Boot 4, Spring Web MVC, Spring Security, Spring Data JPA/Hibernate, Flyway, Jsoup |
| Database  | PostgreSQL (full-text search; PostgreSQL-backed job queue) |
| Frontend  | React 18, TypeScript, Vite, React Router |
| Auth      | JWT access tokens + rotating refresh tokens (custom, in-backend) |
| Tests     | JUnit 5, AssertJ, Mockito, Testcontainers |
| CI        | GitHub Actions (backend build + tests, frontend build) |

The backend is a **modular monolith**: each domain (`auth`, `user`, `item`, `content`,
`collection`, `tag`, `search`, `processing`, `common`) owns its controllers, services,
repositories and entities.

---

## Repository layout

```
TabZero/
├── backend/          # Spring Boot API (modular monolith)
├── frontend/         # React + TypeScript web app
├── infra/            # docker-compose for local Postgres + backend
├── docs/             # architecture, database schema, API, security, decisions (ADRs)
└── render.yaml       # Render deployment blueprint for the backend
```

Design and reference docs live in [`docs/`](./docs): [architecture](./docs/architecture.md),
[database schema](./docs/database-schema.md), [API reference](./docs/api.md),
[security](./docs/security.md), and the [decision records](./docs/decisions).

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

Prefer Docker for the database (and the backend)?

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

### Environment variables

| Variable | Description |
|----------|-------------|
| `DB_URL` | JDBC URL of the PostgreSQL database (use Neon's **direct** endpoint) |
| `DB_USERNAME` / `DB_PASSWORD` | Database credentials |
| `JWT_SECRET` | HMAC signing secret for access tokens (≥ 32 bytes) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed browser origins |
| `COOKIE_SECURE` | `true` over HTTPS (sets the refresh cookie's Secure flag) |
| `COOKIE_SAME_SITE` | `Lax` (same-origin / dev proxy) or `None` (cross-site; forces Secure) |
| `COOKIE_DOMAIN` | Optional cookie domain; blank = host-only |
| `PORT` | HTTP port (default 8080) |

The web app reads one build-time variable, `VITE_API_BASE_URL`: leave it empty for
local dev (the dev server proxies `/api`); set it to the backend origin when the
frontend is deployed on a different domain. Full placeholders:
[`backend/.env.example`](./backend/.env.example).

### Tests

```bash
cd backend && ./mvnw verify      # unit tests always; Testcontainers integration tests when Docker is available
cd frontend && npm run build     # type-check + production build
```

Integration tests use Testcontainers and are automatically skipped when Docker is not
reachable, so they pass locally without Docker and run in CI.

---

## Deployment

The app deploys to free tiers as **Neon** (database) + **Render** (backend) +
**Cloudflare Pages** (frontend):

1. **Database (Neon).** Use the **direct** (non-pooled) connection string for
   `DB_URL` / `DB_USERNAME` / `DB_PASSWORD`. Flyway applies the schema on first boot.
2. **Backend (Render).** A blueprint is included at [`render.yaml`](./render.yaml):
   *New + → Blueprint* → connect this repo, fill in the DB secrets and set
   `CORS_ALLOWED_ORIGINS` to your Pages URL. `JWT_SECRET` is generated once, and
   `COOKIE_SECURE=true` / `COOKIE_SAME_SITE=None` are preset for cross-site cookies.
   Health check path: `/actuator/health`.
3. **Frontend (Cloudflare Pages).** Root directory `frontend`, build command
   `npm run build`, output `dist`, and build variable `VITE_API_BASE_URL` set to the
   Render URL. SPA deep links are handled by
   [`frontend/public/_redirects`](./frontend/public/_redirects).

---

## Security & privacy

- Passwords hashed with BCrypt; refresh tokens stored only as SHA-256 hashes and
  rotated on every use.
- User identity is always derived from the validated token, never from client input,
  and every query is scoped to the authenticated user.
- The URL fetcher blocks loopback/private/link-local destinations (SSRF) and
  re-validates every redirect; fetched HTML is parsed as data, never executed.
- Secrets live in environment variables / `.env` (git-ignored), never in the repo.

More detail in [docs/security.md](./docs/security.md).
