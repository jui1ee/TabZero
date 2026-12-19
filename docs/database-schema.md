# Database schema

The authoritative schema is the Flyway migration
[`backend/src/main/resources/db/migration/V1__init.sql`](../backend/src/main/resources/db/migration/V1__init.sql).
All identifiers are UUIDs; all timestamps are `timestamptz` (UTC).

## Tables

- **users** — accounts. `email` stored normalised, unique. `password_hash` null for
  future provider-only accounts.
- **connected_accounts** — OAuth provider identities (created now, used in a later
  release). Unique `(provider, provider_user_id)`.
- **refresh_tokens** — one row per refresh session; only the SHA-256 `token_hash` is
  stored. Tracks `expires_at`, `revoked_at`, `rotated_from`.
- **content_resources** — shared public metadata per canonical URL, keyed by
  `url_hash` (unique). Holds title/description/site/thumbnail/content-type and
  `extraction_status`.
- **saved_items** — per-user library entries. Unique `(user_id, url_hash)` **where
  `deleted_at IS NULL`** (one live item per URL per user). Has a `search_vector`
  (tsvector) maintained by a trigger.
- **collections** / **item_collections** — collections and their membership
  (composite PK). Unique collection name per user (case-insensitive).
- **tags** / **item_tags** — tags and membership (composite PK). Unique tag name per
  user (case-insensitive).
- **processing_jobs** — DB-backed queue. Indexed on `(status, next_attempt_at)` for
  claiming.
- **ai_summaries** — created now for a later release.
- **audit_logs** — safe event metadata only.

## Full-text search

`saved_items.search_vector` is built by the `saved_items_build_tsv()` trigger from the
item's own fields (title/description overrides, note, original URL) **plus** the shared
resource's title/description/domain, weighted A–D. A GIN index backs
`search_vector @@ plainto_tsquery('english', :q)` with `ts_rank` ordering. When shared
metadata changes, affected items are "touched" so the trigger recomputes their vectors.

## Integrity rules

- Foreign keys everywhere; `ON DELETE CASCADE` on membership/child rows so deleting a
  tag or collection removes memberships but never the saved items.
- Unique constraints enforce deduplication (URLs, tag/collection names, provider ids).
- Indexes follow query patterns: `saved_items(user_id, saved_at DESC)`,
  `(user_id, reading_status, saved_at DESC)`, partial starred index, FK indexes, GIN
  FTS index, and the job-claim index.
