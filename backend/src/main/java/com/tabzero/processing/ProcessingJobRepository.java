package com.tabzero.processing;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessingJobRepository
        extends JpaRepository<ProcessingJob, UUID>, ProcessingJobQueueRepository {

    Optional<ProcessingJob> findBySavedItemId(UUID savedItemId);

    boolean existsByResourceIdAndStatusIn(UUID resourceId, Collection<JobStatus> statuses);

    /** Resets jobs whose processing lease has expired so they can be retried. */
    @Modifying
    @Query("update ProcessingJob j set j.status = com.tabzero.processing.JobStatus.PENDING,"
            + " j.lockedAt = null, j.lockedBy = null"
            + " where j.status = com.tabzero.processing.JobStatus.PROCESSING"
            + " and j.lockedAt < :threshold")
    int reclaimStale(@Param("threshold") Instant threshold);
}
