# 0002 — PostgreSQL full-text search over a separate search engine

**Status:** Accepted

**Context.** Search must cover titles, descriptions, notes, domains and URLs, scoped
per user. Dataset sizes for an MVP are small; adding Elasticsearch/OpenSearch would add
infrastructure, cost and operational burden.

**Decision.** Use PostgreSQL full-text search: a `tsvector` column on `saved_items`
(maintained by a trigger, combining the item's own text with the shared resource's
public metadata), a GIN index, `plainto_tsquery` matching and `ts_rank` ordering.

**Consequences.** No extra infrastructure; search shares the primary database and
transactions. Query plans should be validated with representative data. Semantic search
(pgvector) and trigram/fuzzy matching remain available as later, additive steps if and
when scale or requirements justify them.
