-- TabZero initial schema (Release 1: private library).
-- All timestamps are stored in UTC (timestamptz). UUID primary keys use the
-- built-in gen_random_uuid() (PostgreSQL 13+).

-- ---------------------------------------------------------------------------
-- Users & authentication
-- ---------------------------------------------------------------------------
CREATE TABLE users (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email             TEXT        NOT NULL,                 -- stored normalised (lower-cased, trimmed)
    display_name      TEXT        NOT NULL,
    password_hash     TEXT,                                  -- null for provider-only accounts
    profile_image_url TEXT,
    email_verified_at TIMESTAMPTZ,
    account_status    TEXT        NOT NULL DEFAULT 'ACTIVE',
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_users_email ON users (email);

CREATE TABLE connected_accounts (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    provider         TEXT NOT NULL,                          -- GOOGLE, GITHUB, ...
    provider_user_id TEXT NOT NULL,
    provider_email   TEXT,
    access_token_enc TEXT,                                   -- encrypted at rest; only if a feature needs it
    refresh_token_enc TEXT,
    expires_at       TIMESTAMPTZ,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_connected_accounts_identity UNIQUE (provider, provider_user_id)
);
CREATE INDEX ix_connected_accounts_user ON connected_accounts (user_id);

-- Opaque refresh tokens: only a hash of the token is stored.
CREATE TABLE refresh_tokens (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash   TEXT NOT NULL,
    expires_at   TIMESTAMPTZ NOT NULL,
    revoked_at   TIMESTAMPTZ,
    rotated_from UUID REFERENCES refresh_tokens (id) ON DELETE SET NULL,
    user_agent   TEXT,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_refresh_tokens_hash ON refresh_tokens (token_hash);
CREATE INDEX ix_refresh_tokens_user ON refresh_tokens (user_id);

-- ---------------------------------------------------------------------------
-- Shared, public content metadata (never holds user-private content)
-- ---------------------------------------------------------------------------
CREATE TABLE content_resources (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    url_hash          TEXT        NOT NULL,                  -- SHA-256 of canonical_url
    canonical_url     TEXT        NOT NULL,
    title             TEXT,
    description       TEXT,
    site_name         TEXT,
    domain            TEXT,
    thumbnail_url     TEXT,
    content_type      TEXT,
    extracted_text    TEXT,
    extraction_status TEXT        NOT NULL DEFAULT 'PENDING',
    last_extracted_at TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_content_resources_url_hash ON content_resources (url_hash);
CREATE INDEX ix_content_resources_domain ON content_resources (domain);

-- ---------------------------------------------------------------------------
-- Saved items (per-user library entries)
-- ---------------------------------------------------------------------------
CREATE TABLE saved_items (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id              UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    content_resource_id  UUID REFERENCES content_resources (id) ON DELETE SET NULL,
    original_url         TEXT        NOT NULL,
    canonical_url        TEXT        NOT NULL,
    url_hash             TEXT        NOT NULL,                -- SHA-256 of canonical_url, for per-user dedupe
    title_override       TEXT,
    description_override TEXT,
    personal_note        TEXT,
    source_surface       TEXT        NOT NULL DEFAULT 'WEB',  -- WEB, EXTENSION, ANDROID, IMPORT
    reading_status       TEXT        NOT NULL DEFAULT 'UNREAD',
    is_starred           BOOLEAN     NOT NULL DEFAULT FALSE,
    is_archived          BOOLEAN     NOT NULL DEFAULT FALSE,
    saved_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at           TIMESTAMPTZ,
    search_vector        TSVECTOR
);

-- A user may only have one *live* saved item per canonical URL.
CREATE UNIQUE INDEX ux_saved_items_user_url_live
    ON saved_items (user_id, url_hash)
    WHERE deleted_at IS NULL;

CREATE INDEX ix_saved_items_user_saved_at    ON saved_items (user_id, saved_at DESC);
CREATE INDEX ix_saved_items_user_status      ON saved_items (user_id, reading_status, saved_at DESC);
CREATE INDEX ix_saved_items_user_starred     ON saved_items (user_id, is_starred) WHERE is_starred = TRUE;
CREATE INDEX ix_saved_items_user_archived    ON saved_items (user_id, is_archived);
CREATE INDEX ix_saved_items_resource         ON saved_items (content_resource_id);
CREATE INDEX ix_saved_items_search           ON saved_items USING GIN (search_vector);

-- Maintain the full-text search vector from the item's own fields plus the
-- (public) resource title/description. Runs on every insert/update of an item.
CREATE OR REPLACE FUNCTION saved_items_build_tsv() RETURNS trigger AS $$
DECLARE
    r_title TEXT;
    r_desc  TEXT;
    r_domain TEXT;
BEGIN
    IF NEW.content_resource_id IS NOT NULL THEN
        SELECT title, description, domain
          INTO r_title, r_desc, r_domain
          FROM content_resources
         WHERE id = NEW.content_resource_id;
    END IF;

    NEW.search_vector :=
          setweight(to_tsvector('english', coalesce(NEW.title_override, r_title, '')), 'A')
        || setweight(to_tsvector('english', coalesce(NEW.description_override, r_desc, '')), 'B')
        || setweight(to_tsvector('english', coalesce(NEW.personal_note, '')), 'B')
        || setweight(to_tsvector('english', coalesce(r_domain, '')), 'C')
        || setweight(to_tsvector('english', coalesce(NEW.original_url, '')), 'D');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_saved_items_tsv
    BEFORE INSERT OR UPDATE ON saved_items
    FOR EACH ROW EXECUTE FUNCTION saved_items_build_tsv();

-- ---------------------------------------------------------------------------
-- Collections
-- ---------------------------------------------------------------------------
CREATE TABLE collections (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name        TEXT NOT NULL,
    description TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_collections_user_name ON collections (user_id, lower(name));
CREATE INDEX ix_collections_user ON collections (user_id);

CREATE TABLE item_collections (
    item_id       UUID NOT NULL REFERENCES saved_items (id) ON DELETE CASCADE,
    collection_id UUID NOT NULL REFERENCES collections (id) ON DELETE CASCADE,
    added_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (item_id, collection_id)
);
CREATE INDEX ix_item_collections_collection ON item_collections (collection_id);

-- ---------------------------------------------------------------------------
-- Tags
-- ---------------------------------------------------------------------------
CREATE TABLE tags (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name       TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_tags_user_name ON tags (user_id, lower(name));
CREATE INDEX ix_tags_user ON tags (user_id);

CREATE TABLE item_tags (
    item_id UUID NOT NULL REFERENCES saved_items (id) ON DELETE CASCADE,
    tag_id  UUID NOT NULL REFERENCES tags (id) ON DELETE CASCADE,
    PRIMARY KEY (item_id, tag_id)
);
CREATE INDEX ix_item_tags_tag ON item_tags (tag_id);

-- ---------------------------------------------------------------------------
-- Background processing jobs (PostgreSQL-backed queue)
-- ---------------------------------------------------------------------------
CREATE TABLE processing_jobs (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    saved_item_id     UUID REFERENCES saved_items (id) ON DELETE CASCADE,
    resource_id       UUID REFERENCES content_resources (id) ON DELETE CASCADE,
    job_type          TEXT        NOT NULL DEFAULT 'METADATA',
    status            TEXT        NOT NULL DEFAULT 'PENDING',  -- PENDING, PROCESSING, COMPLETED, FAILED, DEAD
    attempt_count     INTEGER     NOT NULL DEFAULT 0,
    max_attempts      INTEGER     NOT NULL DEFAULT 5,
    next_attempt_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    locked_at         TIMESTAMPTZ,
    locked_by         TEXT,
    last_error_code   TEXT,
    last_error_message TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_processing_jobs_claim ON processing_jobs (status, next_attempt_at);
CREATE INDEX ix_processing_jobs_item ON processing_jobs (saved_item_id);

-- ---------------------------------------------------------------------------
-- AI summaries (populated in a later release; table created now)
-- ---------------------------------------------------------------------------
CREATE TABLE ai_summaries (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    saved_item_id   UUID NOT NULL REFERENCES saved_items (id) ON DELETE CASCADE,
    summary         TEXT,
    key_takeaways   JSONB,
    provider        TEXT,
    model           TEXT,
    content_version TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_ai_summaries_item ON ai_summaries (saved_item_id);

-- ---------------------------------------------------------------------------
-- Audit log (safe metadata only)
-- ---------------------------------------------------------------------------
CREATE TABLE audit_logs (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID REFERENCES users (id) ON DELETE SET NULL,
    event_type    TEXT NOT NULL,
    resource_type TEXT,
    resource_id   UUID,
    metadata      JSONB,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_audit_logs_user ON audit_logs (user_id, created_at DESC);
