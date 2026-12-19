package com.tabzero.processing;

/** Lifecycle of a background processing job. */
public enum JobStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    DEAD
}
