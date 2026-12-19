package com.tabzero.content;

/** Lifecycle of best-effort metadata extraction for a content resource. */
public enum ExtractionStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    PARTIAL,
    FAILED,
    RETRY_WAIT
}
