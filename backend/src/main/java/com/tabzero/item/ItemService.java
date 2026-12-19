package com.tabzero.item;

import com.tabzero.collection.Collection;
import com.tabzero.collection.CollectionService;
import com.tabzero.common.error.ApiException;
import com.tabzero.common.util.UrlNormalizer;
import com.tabzero.common.util.UrlNormalizer.NormalizedUrl;
import com.tabzero.content.ContentResource;
import com.tabzero.content.ContentResourceService;
import com.tabzero.content.ExtractionStatus;
import com.tabzero.item.dto.ItemDetailResponse;
import com.tabzero.item.dto.ItemListItemResponse;
import com.tabzero.item.dto.SaveItemRequest;
import com.tabzero.item.dto.SaveItemResponse;
import com.tabzero.item.dto.UpdateItemRequest;
import com.tabzero.processing.ProcessingService;
import com.tabzero.tag.Tag;
import com.tabzero.tag.TagService;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ItemService {

    private final SavedItemRepository itemRepository;
    private final ContentResourceService contentResourceService;
    private final ProcessingService processingService;
    private final TagService tagService;
    private final CollectionService collectionService;

    public ItemService(
            SavedItemRepository itemRepository,
            ContentResourceService contentResourceService,
            ProcessingService processingService,
            TagService tagService,
            CollectionService collectionService) {
        this.itemRepository = itemRepository;
        this.contentResourceService = contentResourceService;
        this.processingService = processingService;
        this.tagService = tagService;
        this.collectionService = collectionService;
    }

    @Transactional
    public SaveItemResponse save(UUID userId, SaveItemRequest request, SourceSurface defaultSource) {
        NormalizedUrl normalized = UrlNormalizer.normalize(request.url());

        // Duplicate detection: a user keeps one live item per canonical URL.
        var duplicate = itemRepository
                .findByUserIdAndUrlHashAndDeletedAtIsNull(userId, normalized.urlHash());
        if (duplicate.isPresent()) {
            SavedItem existing = loadWithAssociations(userId, duplicate.get().getId());
            return new SaveItemResponse(true, ItemMapper.toDetail(existing));
        }

        ContentResourceService.Holder holder = contentResourceService.getOrCreate(normalized);
        ContentResource resource = holder.resource();

        SavedItem item = new SavedItem(
                userId,
                request.url().trim(),
                normalized.canonicalUrl(),
                normalized.urlHash(),
                resolveSource(request.source(), defaultSource));
        item.setContentResource(resource);
        if (StringUtils.hasText(request.title())) {
            item.setTitleOverride(request.title().trim());
        }
        if (StringUtils.hasText(request.note())) {
            item.setPersonalNote(request.note());
        }
        itemRepository.save(item);

        if (request.tags() != null) {
            for (String tagName : request.tags()) {
                if (StringUtils.hasText(tagName)) {
                    Tag tag = tagService.getOrCreate(userId, tagName);
                    item.getTags().add(tag);
                }
            }
        }
        if (request.collectionId() != null) {
            Collection collection = collectionService.getOwned(userId, request.collectionId());
            item.getCollections().add(collection);
        }

        if (holder.createdNew() || resource.getExtractionStatus() != ExtractionStatus.COMPLETED) {
            processingService.enqueueMetadata(item.getId(), resource.getId());
        }

        return new SaveItemResponse(false, ItemMapper.toDetail(item));
    }

    @Transactional(readOnly = true)
    public Page<ItemListItemResponse> list(UUID userId, LibraryQuery query, Pageable pageable) {
        return itemRepository.search(userId, query, pageable).map(ItemMapper::toListItem);
    }

    @Transactional(readOnly = true)
    public ItemDetailResponse getDetail(UUID userId, UUID itemId) {
        SavedItem item = loadWithAssociations(userId, itemId);
        return ItemMapper.toDetail(item);
    }

    @Transactional
    public ItemDetailResponse update(UUID userId, UUID itemId, UpdateItemRequest request) {
        SavedItem item = loadOwned(userId, itemId);
        if (request.title() != null) {
            item.setTitleOverride(blankToNull(request.title()));
        }
        if (request.description() != null) {
            item.setDescriptionOverride(blankToNull(request.description()));
        }
        if (request.note() != null) {
            item.setPersonalNote(blankToNull(request.note()));
        }
        if (request.readingStatus() != null) {
            item.setReadingStatus(request.readingStatus());
        }
        return ItemMapper.toDetail(item);
    }

    @Transactional
    public void delete(UUID userId, UUID itemId) {
        SavedItem item = loadOwned(userId, itemId);
        item.setDeletedAt(Instant.now());
    }

    @Transactional
    public ItemDetailResponse setStarred(UUID userId, UUID itemId, boolean starred) {
        SavedItem item = loadOwned(userId, itemId);
        item.setStarred(starred);
        return ItemMapper.toDetail(item);
    }

    @Transactional
    public ItemDetailResponse setArchived(UUID userId, UUID itemId, boolean archived) {
        SavedItem item = loadOwned(userId, itemId);
        item.setArchived(archived);
        return ItemMapper.toDetail(item);
    }

    @Transactional
    public ItemDetailResponse retryProcessing(UUID userId, UUID itemId) {
        SavedItem item = loadOwned(userId, itemId);
        ContentResource resource = item.getContentResource();
        if (resource != null) {
            resource.setExtractionStatus(ExtractionStatus.PENDING);
            processingService.retryMetadata(item.getId(), resource.getId());
        }
        return ItemMapper.toDetail(item);
    }

    @Transactional
    public ItemDetailResponse addTag(UUID userId, UUID itemId, UUID tagId) {
        SavedItem item = loadOwned(userId, itemId);
        Tag tag = tagService.getOwned(userId, tagId);
        item.getTags().add(tag);
        return ItemMapper.toDetail(item);
    }

    @Transactional
    public ItemDetailResponse removeTag(UUID userId, UUID itemId, UUID tagId) {
        SavedItem item = loadOwned(userId, itemId);
        item.getTags().removeIf(t -> t.getId().equals(tagId));
        return ItemMapper.toDetail(item);
    }

    @Transactional
    public ItemDetailResponse addToCollection(UUID userId, UUID itemId, UUID collectionId) {
        SavedItem item = loadOwned(userId, itemId);
        Collection collection = collectionService.getOwned(userId, collectionId);
        item.getCollections().add(collection);
        return ItemMapper.toDetail(item);
    }

    @Transactional
    public ItemDetailResponse removeFromCollection(UUID userId, UUID itemId, UUID collectionId) {
        SavedItem item = loadOwned(userId, itemId);
        item.getCollections().removeIf(c -> c.getId().equals(collectionId));
        return ItemMapper.toDetail(item);
    }

    private SavedItem loadOwned(UUID userId, UUID itemId) {
        return itemRepository.findByIdAndUserIdAndDeletedAtIsNull(itemId, userId)
                .orElseThrow(() -> ApiException.notFound("Item not found"));
    }

    private SavedItem loadWithAssociations(UUID userId, UUID itemId) {
        return itemRepository
                .findWithAssociationsByIdAndUserIdAndDeletedAtIsNull(itemId, userId)
                .orElseThrow(() -> ApiException.notFound("Item not found"));
    }

    private static SourceSurface resolveSource(String requested, SourceSurface fallback) {
        if (!StringUtils.hasText(requested)) {
            return fallback;
        }
        try {
            return SourceSurface.valueOf(requested.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    private static String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
