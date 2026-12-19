# Architecture

TabZero is a **modular monolith**: one Spring Boot deployment with clear module
boundaries, chosen for operational simplicity while keeping clean seams for later
extraction (see [decisions/0001](./decisions/0001-modular-monolith.md)).

## Components

```
React web app (Vite)  ──HTTP/JSON──►  Spring Boot API  ──JDBC──►  PostgreSQL
     (browser)                        (modular monolith)          (data + job queue + FTS)
                                            │
                                            └── background worker ──► fetches page metadata (Jsoup)
```

## Backend modules (`com.tabzero.*`)

| Module | Responsibility |
|--------|----------------|
| `config` | Security, CORS, JPA auditing, `@ConfigurationProperties` |
| `common` | Error envelope + handler, security helpers, correlation id, `UrlNormalizer`, paging |
| `auth` | Register/login/refresh/logout, JWT issue/verify, refresh-token rotation |
| `user` | User entity, profile, email normalisation |
| `item` | Saved items: save, list/search, detail, edit, star/archive/delete, memberships |
| `content` | Shared content-resource metadata, SSRF guard, Jsoup metadata extractor |
| `collection` | Collections CRUD |
| `tag` | Tags CRUD + get-or-create |
| `search` | Search endpoint (reuses the user-scoped library query) |
| `processing` | DB-backed job queue: enqueue, atomic claim, worker, retry/backoff |

Rules: no circular module dependencies; controllers stay thin; services hold business
logic and own transactions; repositories are Spring Data JPA (plus a few native
queries for full-text search and job claiming).

## Request flow: save a URL

1. `POST /api/v1/items` → `ItemController` (authenticated; user id from the token).
2. `ItemService.save` normalises the URL, checks for a per-user duplicate.
3. Finds or creates the shared `content_resources` row and creates the `saved_items`
   row **plus** a `processing_jobs` row in one transaction.
4. Returns the item immediately with `extractionStatus = PENDING`.
5. `ProcessingWorker` (scheduled) reclaims stale jobs, atomically claims a batch
   (`FOR UPDATE SKIP LOCKED`), and `MetadataJobProcessor` fetches metadata, updates the
   resource, and refreshes affected items' search vectors.

## Data ownership & privacy

- `content_resources` holds only **public** metadata and may be shared across users.
- `saved_items` and all organisation data are **per-user** and scoped by the
  authenticated user id in every query.

## Key technology choices

- PostgreSQL full-text search instead of a separate search engine
  ([decisions/0002](./decisions/0002-postgres-fts.md)).
- Custom JWT auth in-backend ([decisions/0003](./decisions/0003-custom-auth.md)).
- PostgreSQL-backed job queue instead of a broker
  ([decisions/0004](./decisions/0004-postgres-job-queue.md)).
- Shared content metadata vs. per-user extraction
  ([decisions/0005](./decisions/0005-shared-content-metadata.md)).
