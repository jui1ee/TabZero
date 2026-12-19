package com.tabzero.item;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SavedItemRepository
        extends JpaRepository<SavedItem, UUID>, SavedItemQueryRepository {

    Optional<SavedItem> findByIdAndUserIdAndDeletedAtIsNull(UUID id, UUID userId);

    /** For duplicate detection: the user's live item for a canonical URL, if any. */
    Optional<SavedItem> findByUserIdAndUrlHashAndDeletedAtIsNull(UUID userId, String urlHash);

    /** Loads an item with its tags and collections eagerly (for the detail view). */
    @EntityGraph(attributePaths = {"tags", "collections", "contentResource"})
    Optional<SavedItem> findWithAssociationsByIdAndUserIdAndDeletedAtIsNull(UUID id, UUID userId);

    List<SavedItem> findByContentResourceIdAndDeletedAtIsNull(UUID contentResourceId);

    /**
     * Touches every live item for a resource so the BEFORE-UPDATE trigger rebuilds
     * each item's full-text vector after shared metadata changes.
     */
    @Modifying
    @Query(value = "UPDATE saved_items SET updated_at = now()"
            + " WHERE content_resource_id = :resourceId AND deleted_at IS NULL", nativeQuery = true)
    int refreshSearchForResource(@Param("resourceId") UUID resourceId);
}
