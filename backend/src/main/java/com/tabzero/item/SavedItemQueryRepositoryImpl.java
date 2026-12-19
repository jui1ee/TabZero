package com.tabzero.item;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

/**
 * Dynamic, parameterised, user-scoped library listing. Builds native SQL so that
 * PostgreSQL full-text ranking and conditional joins stay efficient. The user id
 * is always bound server-side and is never derived from client input.
 */
public class SavedItemQueryRepositoryImpl implements SavedItemQueryRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<SavedItem> search(UUID userId, LibraryQuery query, Pageable pageable) {
        Map<String, Object> params = new LinkedHashMap<>();
        StringBuilder where = new StringBuilder(" WHERE si.user_id = :userId AND si.deleted_at IS NULL");
        params.put("userId", userId);

        if (query.status() != null) {
            where.append(" AND si.reading_status = :status");
            params.put("status", query.status().name());
        }
        if (query.source() != null) {
            where.append(" AND si.source_surface = :source");
            params.put("source", query.source().name());
        }
        if (query.contentType() != null && !query.contentType().isBlank()) {
            where.append(" AND cr.content_type = :contentType");
            params.put("contentType", query.contentType());
        }
        if (query.starred() != null) {
            where.append(" AND si.is_starred = :starred");
            params.put("starred", query.starred());
        }
        if (query.archived() != null) {
            where.append(" AND si.is_archived = :archived");
            params.put("archived", query.archived());
        }
        if (query.tagId() != null) {
            where.append(" AND EXISTS (SELECT 1 FROM item_tags it"
                    + " WHERE it.item_id = si.id AND it.tag_id = :tagId)");
            params.put("tagId", query.tagId());
        }
        if (query.collectionId() != null) {
            where.append(" AND EXISTS (SELECT 1 FROM item_collections ic"
                    + " WHERE ic.item_id = si.id AND ic.collection_id = :collectionId)");
            params.put("collectionId", query.collectionId());
        }
        if (query.from() != null) {
            where.append(" AND si.saved_at >= :fromTs");
            params.put("fromTs", query.from());
        }
        if (query.to() != null) {
            where.append(" AND si.saved_at <= :toTs");
            params.put("toTs", query.to());
        }
        if (query.hasTextQuery()) {
            where.append(" AND si.search_vector @@ plainto_tsquery('english', :q)");
            params.put("q", query.q().trim());
        }

        String from = " FROM saved_items si LEFT JOIN content_resources cr"
                + " ON cr.id = si.content_resource_id";

        // Count.
        Query countQuery = em.createNativeQuery("SELECT count(*)" + from + where);
        bind(countQuery, params);
        long total = ((Number) countQuery.getSingleResult()).longValue();

        List<UUID> ids = new ArrayList<>();
        if (total > 0) {
            String orderBy = buildOrderBy(query);
            Query idQuery = em.createNativeQuery("SELECT si.id" + from + where + orderBy);
            bind(idQuery, params);
            idQuery.setFirstResult((int) pageable.getOffset());
            idQuery.setMaxResults(pageable.getPageSize());
            @SuppressWarnings("unchecked")
            List<Object> rawIds = idQuery.getResultList();
            for (Object raw : rawIds) {
                ids.add(toUuid(raw));
            }
        }

        if (ids.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, total);
        }

        List<SavedItem> items = em.createQuery(
                        "SELECT si FROM SavedItem si LEFT JOIN FETCH si.contentResource"
                                + " WHERE si.id IN :ids", SavedItem.class)
                .setParameter("ids", ids)
                .getResultList();

        // Preserve the ranked/sorted order produced by the native query.
        Map<UUID, Integer> order = new LinkedHashMap<>();
        for (int i = 0; i < ids.size(); i++) {
            order.put(ids.get(i), i);
        }
        items.sort(Comparator.comparingInt(it -> order.getOrDefault(it.getId(), Integer.MAX_VALUE)));

        return new PageImpl<>(items, pageable, total);
    }

    private String buildOrderBy(LibraryQuery query) {
        LibrarySort sort = query.sort() != null ? query.sort() : LibrarySort.NEWEST;
        return switch (sort) {
            case OLDEST -> " ORDER BY si.saved_at ASC";
            case TITLE -> " ORDER BY lower(coalesce(si.title_override, cr.title, si.canonical_url)) ASC";
            case RELEVANCE -> query.hasTextQuery()
                    ? " ORDER BY ts_rank(si.search_vector, plainto_tsquery('english', :q)) DESC,"
                            + " si.saved_at DESC"
                    : " ORDER BY si.saved_at DESC";
            case NEWEST -> " ORDER BY si.saved_at DESC";
        };
    }

    private static void bind(Query query, Map<String, Object> params) {
        params.forEach(query::setParameter);
    }

    private static UUID toUuid(Object raw) {
        if (raw instanceof UUID uuid) {
            return uuid;
        }
        return UUID.fromString(raw.toString());
    }
}
