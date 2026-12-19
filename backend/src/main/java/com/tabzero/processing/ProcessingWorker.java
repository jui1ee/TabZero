package com.tabzero.processing;

import com.tabzero.config.ProcessingProperties;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Polls the DB-backed queue: reclaims abandoned jobs, atomically claims a batch,
 * and processes each claimed job in its own transaction. Safe to run as a single
 * in-process worker on the modular monolith; claiming uses SKIP LOCKED so adding
 * more instances later is safe too.
 */
@Component
public class ProcessingWorker {

    private static final Logger log = LoggerFactory.getLogger(ProcessingWorker.class);

    private final ProcessingService processingService;
    private final MetadataJobProcessor processor;
    private final ProcessingProperties properties;
    private final String workerId;

    public ProcessingWorker(
            ProcessingService processingService,
            MetadataJobProcessor processor,
            ProcessingProperties properties) {
        this.processingService = processingService;
        this.processor = processor;
        this.properties = properties;
        this.workerId = "worker-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Scheduled(
            fixedDelayString = "${tabzero.processing.poll-interval}",
            initialDelayString = "${tabzero.processing.poll-interval}")
    public void poll() {
        try {
            Instant staleThreshold = Instant.now().minus(properties.getLockTimeout());
            List<UUID> claimed = processingService.reclaimAndClaim(
                    workerId, properties.getBatchSize(), staleThreshold);
            for (UUID jobId : claimed) {
                try {
                    processor.process(jobId);
                } catch (Exception e) {
                    // A job failing must never stop the batch or the worker loop.
                    log.warn("Job {} processing threw: {}", jobId, e.toString());
                }
            }
        } catch (Exception e) {
            log.error("Processing poll cycle failed", e);
        }
    }
}
