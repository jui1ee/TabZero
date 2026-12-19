# 0005 — Shared content metadata vs. per-user extraction

**Status:** Accepted

**Context.** Many users may save the same popular URL. Re-fetching and re-storing its
public metadata per user wastes work and storage, but user content must stay private.

**Decision.** Split storage into two tables:
- `content_resources` — **shared, public** metadata keyed by canonical `url_hash`
  (title, description, site name, thumbnail, content type, extraction status).
- `saved_items` — **per-user** entries referencing a resource, holding only private
  data (overrides, personal note, reading status, stars, collections, tags).

Metadata is fetched once per resource; the first saver's job enriches it for everyone.

**Consequences.** Efficient and de-duplicated enrichment. A strict rule applies: only
verified public metadata goes in `content_resources`; nothing user-private is ever
stored there, preventing leakage across users through the shared cache. Each item's
search vector still mixes in its own private fields so search stays per-user.
