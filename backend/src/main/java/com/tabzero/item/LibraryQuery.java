package com.tabzero.item;

import java.time.Instant;
import java.util.UUID;

/**
 * Filter/search criteria for listing a user's library. Any field may be null
 * (meaning "no constraint"). User scoping is applied separately and is never
 * taken from this object.
 */
public record LibraryQuery(
        String q,
        ReadingStatus status,
        SourceSurface source,
        String contentType,
        UUID tagId,
        UUID collectionId,
        Boolean starred,
        Boolean archived,
        Instant from,
        Instant to,
        LibrarySort sort) {

    public boolean hasTextQuery() {
        return q != null && !q.isBlank();
    }
}
