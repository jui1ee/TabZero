package com.tabzero.processing;

import com.tabzero.config.ProcessingProperties;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Entry point for enqueueing background work. */
@Service
public class ProcessingService {

    private static final List<JobStatus> ACTIVE = List.of(JobStatus.PENDING, JobStatus.PROCESSING);

    private final ProcessingJobRepository jobRepository;
    private final ProcessingProperties properties;

    public ProcessingService(
            ProcessingJobRepository jobRepository, ProcessingProperties properties) {
        this.jobRepository = jobRepository;
        this.properties = properties;
    }

    /** Enqueues a metadata job for a resource unless one is already active for it. */
    @Transactional
    public void enqueueMetadata(UUID savedItemId, UUID resourceId) {
        if (jobRepository.existsByResourceIdAndStatusIn(resourceId, ACTIVE)) {
            return;
        }
        jobRepository.save(new ProcessingJob(
                savedItemId, resourceId, JobType.METADATA, properties.getMaxAttempts()));
    }

    /**
     * Reclaims abandoned jobs and atomically claims a due batch, all in one
     * committed transaction so the processor (new transaction) sees PROCESSING rows.
     */
    @Transactional
    public List<UUID> reclaimAndClaim(String worker, int batchSize, Instant staleThreshold) {
        jobRepository.reclaimStale(staleThreshold);
        return jobRepository.claimBatch(worker, batchSize);
    }

    /** Re-enqueues metadata processing (user-triggered retry). */
    @Transactional
    public void retryMetadata(UUID savedItemId, UUID resourceId) {
        if (jobRepository.existsByResourceIdAndStatusIn(resourceId, ACTIVE)) {
            return;
        }
        jobRepository.save(new ProcessingJob(
                savedItemId, resourceId, JobType.METADATA, properties.getMaxAttempts()));
    }
}
