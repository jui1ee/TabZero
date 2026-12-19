package com.tabzero.item.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Full item detail including resolved metadata and associations. */
public record ItemDetailResponse(
        UUID id,
        String title,
        String description,
        String titleOverride,
        String descriptionOverride,
        String personalNote,
        String originalUrl,
        String canonicalUrl,
        String domain,
        String siteName,
        String thumbnailUrl,
        String contentType,
        String readingStatus,
        boolean starred,
        boolean archived,
        String source,
        String extractionStatus,
        Instant savedAt,
        Instant updatedAt,
        Instant lastExtractedAt,
        List<TagResponse> tags,
        List<CollectionRefResponse> collections) {

    public record TagResponse(UUID id, String name) {
    }

    public record CollectionRefResponse(UUID id, String name) {
    }
}
