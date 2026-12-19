package com.tabzero.item;

import com.tabzero.content.ContentResource;
import com.tabzero.content.ExtractionStatus;
import com.tabzero.item.dto.ItemDetailResponse;
import com.tabzero.item.dto.ItemListItemResponse;
import java.util.Comparator;
import java.util.List;

/** Maps {@link SavedItem} entities to API DTOs, resolving overrides over shared metadata. */
public final class ItemMapper {

    private ItemMapper() {
    }

    public static ItemListItemResponse toListItem(SavedItem item) {
        ContentResource r = item.getContentResource();
        return new ItemListItemResponse(
                item.getId(),
                resolvedTitle(item, r),
                item.getOriginalUrl(),
                r != null ? r.getDomain() : null,
                r != null ? r.getThumbnailUrl() : null,
                r != null ? r.getContentType() : null,
                item.getReadingStatus().name(),
                item.isStarred(),
                item.isArchived(),
                item.getSourceSurface().name(),
                extractionStatus(r),
                item.getSavedAt());
    }

    public static ItemDetailResponse toDetail(SavedItem item) {
        ContentResource r = item.getContentResource();

        List<ItemDetailResponse.TagResponse> tags = item.getTags().stream()
                .sorted(Comparator.comparing(t -> t.getName().toLowerCase()))
                .map(t -> new ItemDetailResponse.TagResponse(t.getId(), t.getName()))
                .toList();

        List<ItemDetailResponse.CollectionRefResponse> collections = item.getCollections().stream()
                .sorted(Comparator.comparing(c -> c.getName().toLowerCase()))
                .map(c -> new ItemDetailResponse.CollectionRefResponse(c.getId(), c.getName()))
                .toList();

        return new ItemDetailResponse(
                item.getId(),
                resolvedTitle(item, r),
                resolvedDescription(item, r),
                item.getTitleOverride(),
                item.getDescriptionOverride(),
                item.getPersonalNote(),
                item.getOriginalUrl(),
                item.getCanonicalUrl(),
                r != null ? r.getDomain() : null,
                r != null ? r.getSiteName() : null,
                r != null ? r.getThumbnailUrl() : null,
                r != null ? r.getContentType() : null,
                item.getReadingStatus().name(),
                item.isStarred(),
                item.isArchived(),
                item.getSourceSurface().name(),
                extractionStatus(r),
                item.getSavedAt(),
                item.getUpdatedAt(),
                r != null ? r.getLastExtractedAt() : null,
                tags,
                collections);
    }

    private static String resolvedTitle(SavedItem item, ContentResource r) {
        if (notBlank(item.getTitleOverride())) {
            return item.getTitleOverride();
        }
        if (r != null && notBlank(r.getTitle())) {
            return r.getTitle();
        }
        if (r != null && notBlank(r.getDomain())) {
            return r.getDomain();
        }
        return item.getCanonicalUrl();
    }

    private static String resolvedDescription(SavedItem item, ContentResource r) {
        if (notBlank(item.getDescriptionOverride())) {
            return item.getDescriptionOverride();
        }
        return r != null ? r.getDescription() : null;
    }

    private static String extractionStatus(ContentResource r) {
        ExtractionStatus status = r != null ? r.getExtractionStatus() : ExtractionStatus.PENDING;
        return status != null ? status.name() : ExtractionStatus.PENDING.name();
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}
