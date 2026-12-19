package com.tabzero.processing;

import java.util.List;
import java.util.UUID;

/** Custom atomic job-claiming not expressible as a derived query. */
public interface ProcessingJobQueueRepository {

    /**
     * Atomically claims up to {@code batchSize} due PENDING jobs, marking them
     * PROCESSING and incrementing their attempt count, using
     * {@code FOR UPDATE SKIP LOCKED} so concurrent workers never claim the same job.
     *
     * @return the ids of the claimed jobs
     */
    List<UUID> claimBatch(String worker, int batchSize);
}
