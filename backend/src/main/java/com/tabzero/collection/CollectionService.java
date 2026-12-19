package com.tabzero.collection;

import com.tabzero.collection.dto.CollectionRequest;
import com.tabzero.collection.dto.CollectionResponse;
import com.tabzero.common.error.ApiException;
import com.tabzero.common.error.ErrorCode;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;

    public CollectionService(CollectionRepository collectionRepository) {
        this.collectionRepository = collectionRepository;
    }

    @Transactional(readOnly = true)
    public List<CollectionResponse> list(UUID userId) {
        return collectionRepository.findByUserIdOrderByNameAsc(userId).stream()
                .map(CollectionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CollectionResponse get(UUID userId, UUID id) {
        return CollectionResponse.from(getOwned(userId, id));
    }

    @Transactional
    public CollectionResponse create(UUID userId, CollectionRequest request) {
        String name = request.name().trim();
        if (collectionRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new ApiException(ErrorCode.DUPLICATE, "A collection with this name already exists");
        }
        Collection collection = new Collection(userId, name, trimDescription(request.description()));
        return CollectionResponse.from(collectionRepository.save(collection));
    }

    @Transactional
    public CollectionResponse update(UUID userId, UUID id, CollectionRequest request) {
        Collection collection = getOwned(userId, id);
        String name = request.name().trim();
        if (!collection.getName().equalsIgnoreCase(name)
                && collectionRepository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new ApiException(ErrorCode.DUPLICATE, "A collection with this name already exists");
        }
        collection.setName(name);
        collection.setDescription(trimDescription(request.description()));
        return CollectionResponse.from(collection);
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        Collection collection = getOwned(userId, id);
        // DB ON DELETE CASCADE removes item_collections rows; saved items remain.
        collectionRepository.delete(collection);
    }

    @Transactional(readOnly = true)
    public Collection getOwned(UUID userId, UUID id) {
        return collectionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Collection not found"));
    }

    private static String trimDescription(String description) {
        return StringUtils.hasText(description) ? description.trim() : null;
    }
}
