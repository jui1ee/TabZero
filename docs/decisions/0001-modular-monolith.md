# 0001 — Modular monolith over microservices

**Status:** Accepted

**Context.** TabZero is an MVP built by a small team on free-tier hosting. The domains
(auth, items, content, collections, tags, search, processing) are cohesive and share a
single PostgreSQL database.

**Decision.** Build a single Spring Boot deployment with clear internal module
boundaries (one package per domain, each owning its controllers/services/
repositories/entities, no circular dependencies). No microservices, message broker or
distributed system until a demonstrated need.

**Consequences.** Simple deployment, local debugging and transactions spanning related
writes. Module seams keep later extraction possible. Scaling is vertical plus more
instances of the same app (the job queue already uses `SKIP LOCKED` to stay correct
with multiple workers).
