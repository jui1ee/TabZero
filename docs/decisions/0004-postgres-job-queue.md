# 0004 — PostgreSQL-backed job queue over an external broker

**Status:** Accepted

**Context.** Metadata extraction must run asynchronously, survive restarts, retry
transient failures and avoid duplicate processing — without adding Kafka/RabbitMQ/Redis
to a free-tier deployment.

**Decision.** Use a `processing_jobs` table as the queue. A scheduled worker:
1. reclaims jobs whose processing lease has expired,
2. atomically claims a due batch with `SELECT … FOR UPDATE SKIP LOCKED` then marks them
   `PROCESSING` (incrementing the attempt count),
3. processes each job in its own transaction, with bounded exponential backoff + jitter
   on transient failures and a terminal `DEAD` state when retries are exhausted.

**Consequences.** No extra infrastructure; jobs share the database and its durability.
`SKIP LOCKED` makes it safe to run multiple app instances. For very high throughput a
dedicated broker could be introduced later, but it is unnecessary at MVP scale.
