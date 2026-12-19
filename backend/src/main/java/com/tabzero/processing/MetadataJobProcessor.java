package com.tabzero.processing;

import com.tabzero.content.ContentResource;
import com.tabzero.content.ContentResourceRepository;
import com.tabzero.content.ExtractionException;
import com.tabzero.content.ExtractionResult;
import com.tabzero.content.ExtractionStatus;
import com.tabzero.content.MetadataExtractor;
import com.tabzero.item.SavedItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Processes a single claimed metadata job in its own transaction. */
@Component
public class MetadataJobProcessor {

    private static final Logger log = LoggerFactory.getLogger(MetadataJobProcessor.class);
    private static final Duration BASE_BACKOFF = Duration.ofSeconds(30);
    private static final Duration MAX_BACKOFF = Duration.ofHours(1);

    private final ProcessingJobRepository jobRepository;
    private final ContentResourceRepository resourceRepository;
    private final SavedItemRepository savedItemRepository;
    private final MetadataExtractor extractor;

    public MetadataJobProcessor(
            ProcessingJobRepository jobRepository,
            ContentResourceRepository resourceRepository,
            SavedItemRepository savedItemRepository,
            MetadataExtractor extractor) {
        this.jobRepository = jobRepository;
        this.resourceRepository = resourceRepository;
        this.savedItemRepository = savedItemRepository;
        this.extractor = extractor;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void process(UUID jobId) {
        ProcessingJob job = jobRepository.findById(jobId).orElse(null);
        if (job == null || job.getStatus() != JobStatus.PROCESSING) {
            return;
        }
        ContentResource resource = job.getResourceId() == null
                ? null
                : resourceRepository.findById(job.getResourceId()).orElse(null);
        if (resource == null) {
            job.setStatus(JobStatus.DEAD);
            job.setLastErrorCode("NO_RESOURCE");
            return;
        }
        if (resource.getExtractionStatus() == ExtractionStatus.COMPLETED) {
            job.setStatus(JobStatus.COMPLETED); // idempotent: already done by a concurrent save
            return;
        }

        try {
            ExtractionResult result = extractor.extract(resource.getCanonicalUrl());
            applyResult(resource, result);
            resource.setLastExtractedAt(Instant.now());
            savedItemRepository.refreshSearchForResource(resource.getId());
            job.setStatus(JobStatus.COMPLETED);
            job.setLastErrorCode(null);
            job.setLastErrorMessage(null);
        } catch (ExtractionException e) {
            handleFailure(job, resource, e.getErrorCode(), e.getMessage(), e.isTransient());
        } catch (Exception e) {
            // Unexpected: retry conservatively, do not leak details into stored error.
            log.warn("Unexpected extraction error for job {}: {}", jobId, e.toString());
            handleFailure(job, resource, "UNEXPECTED", "Unexpected processing error", true);
        }
    }

    private void applyResult(ContentResource resource, ExtractionResult result) {
        if (result.title() != null) {
            resource.setTitle(result.title());
        }
        if (result.description() != null) {
            resource.setDescription(result.description());
        }
        if (result.siteName() != null) {
            resource.setSiteName(result.siteName());
        }
        if (result.thumbnailUrl() != null) {
            resource.setThumbnailUrl(result.thumbnailUrl());
        }
        if (result.contentType() != null) {
            resource.setContentType(result.contentType());
        }
        resource.setExtractionStatus(result.status());
    }

    private void handleFailure(
            ProcessingJob job, ContentResource resource, String code, String message,
            boolean retryable) {
        job.setLastErrorCode(code);
        job.setLastErrorMessage(truncate(message));
        resource.setLastExtractedAt(Instant.now());

        if (retryable && job.getAttemptCount() < job.getMaxAttempts()) {
            job.setStatus(JobStatus.PENDING);
            job.setLockedAt(null);
            job.setLockedBy(null);
            job.setNextAttemptAt(Instant.now().plus(backoff(job.getAttemptCount())));
            resource.setExtractionStatus(ExtractionStatus.RETRY_WAIT);
        } else {
            job.setStatus(JobStatus.DEAD);
            resource.setExtractionStatus(ExtractionStatus.FAILED);
        }
    }

    private Duration backoff(int attempt) {
        long base = BASE_BACKOFF.toMillis() * (1L << Math.min(attempt - 1, 6));
        long capped = Math.min(base, MAX_BACKOFF.toMillis());
        long jitter = ThreadLocalRandom.current().nextLong(capped / 4 + 1);
        return Duration.ofMillis(capped - capped / 8 + jitter);
    }

    private static String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() > 500 ? value.substring(0, 500) : value;
    }
}
