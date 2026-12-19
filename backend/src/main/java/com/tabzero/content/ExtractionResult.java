package com.tabzero.content;

/** Outcome of a best-effort metadata extraction. */
public record ExtractionResult(
        ExtractionStatus status,
        String title,
        String description,
        String siteName,
        String thumbnailUrl,
        String contentType,
        String extractedText) {
}
