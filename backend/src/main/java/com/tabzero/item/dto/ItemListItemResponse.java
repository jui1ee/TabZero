package com.tabzero.item.dto;

import java.time.Instant;
import java.util.UUID;

/** Compact projection for library/inbox lists (no heavy text, no associations). */
public record ItemListItemResponse(
        UUID id,
        String title,
        String originalUrl,
        String domain,
        String thumbnailUrl,
        String contentType,
        String readingStatus,
        boolean starred,
        boolean archived,
        String source,
        String extractionStatus,
        Instant savedAt) {
}
