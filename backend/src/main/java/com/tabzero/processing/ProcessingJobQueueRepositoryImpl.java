package com.tabzero.processing;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Atomic job claiming: locks a batch of due PENDING jobs with FOR UPDATE SKIP
 * LOCKED, then marks them PROCESSING. Both statements run in the caller's
 * transaction, so concurrent workers never claim the same job.
 */
public class ProcessingJobQueueRepositoryImpl implements ProcessingJobQueueRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<UUID> claimBatch(String worker, int batchSize) {
        @SuppressWarnings("unchecked")
        List<Object> rows = em.createNativeQuery(
                        "SELECT id FROM processing_jobs"
                                + " WHERE status = 'PENDING' AND next_attempt_at <= now()"
                                + " ORDER BY next_attempt_at"
                                + " LIMIT :batchSize"
                                + " FOR UPDATE SKIP LOCKED")
                .setParameter("batchSize", batchSize)
                .getResultList();

        List<UUID> ids = new ArrayList<>(rows.size());
        for (Object row : rows) {
            ids.add(row instanceof UUID uuid ? uuid : UUID.fromString(row.toString()));
        }
        if (ids.isEmpty()) {
            return ids;
        }

        em.createNativeQuery(
                        "UPDATE processing_jobs"
                                + " SET status = 'PROCESSING', locked_at = now(), locked_by = :worker,"
                                + "     attempt_count = attempt_count + 1, updated_at = now()"
                                + " WHERE id IN (:ids)")
                .setParameter("worker", worker)
                .setParameter("ids", ids)
                .executeUpdate();

        return ids;
    }
}
