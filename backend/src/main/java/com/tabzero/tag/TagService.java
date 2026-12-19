package com.tabzero.tag;

import com.tabzero.common.error.ApiException;
import com.tabzero.common.error.ErrorCode;
import com.tabzero.tag.dto.TagResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public List<TagResponse> list(UUID userId) {
        return tagRepository.findByUserIdOrderByNameAsc(userId).stream()
                .map(TagResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TagResponse> suggest(UUID userId, String prefix) {
        String normalized = normalizeName(prefix);
        if (normalized.isEmpty()) {
            return List.of();
        }
        return tagRepository
                .findTop10ByUserIdAndNameStartingWithIgnoreCaseOrderByNameAsc(userId, normalized)
                .stream()
                .map(TagResponse::from)
                .toList();
    }

    @Transactional
    public TagResponse create(UUID userId, String rawName) {
        return TagResponse.from(getOrCreate(userId, rawName));
    }

    /** Finds a user's tag by name (case-insensitive) or creates it. */
    @Transactional
    public Tag getOrCreate(UUID userId, String rawName) {
        String name = requireName(rawName);
        return tagRepository.findByUserIdAndNameIgnoreCase(userId, name)
                .orElseGet(() -> {
                    try {
                        return tagRepository.saveAndFlush(new Tag(userId, name));
                    } catch (DataIntegrityViolationException race) {
                        return tagRepository.findByUserIdAndNameIgnoreCase(userId, name)
                                .orElseThrow(() -> race);
                    }
                });
    }

    @Transactional
    public TagResponse rename(UUID userId, UUID tagId, String rawName) {
        String name = requireName(rawName);
        Tag tag = getOwned(userId, tagId);
        if (!tag.getName().equalsIgnoreCase(name)
                && tagRepository.findByUserIdAndNameIgnoreCase(userId, name).isPresent()) {
            throw new ApiException(ErrorCode.DUPLICATE, "A tag with this name already exists");
        }
        tag.setName(name);
        return TagResponse.from(tag);
    }

    @Transactional
    public void delete(UUID userId, UUID tagId) {
        Tag tag = getOwned(userId, tagId);
        // DB ON DELETE CASCADE removes item_tags rows; saved items are untouched.
        tagRepository.delete(tag);
    }

    @Transactional(readOnly = true)
    public Tag getOwned(UUID userId, UUID tagId) {
        return tagRepository.findByIdAndUserId(tagId, userId)
                .orElseThrow(() -> ApiException.notFound("Tag not found"));
    }

    private String requireName(String rawName) {
        String name = normalizeName(rawName);
        if (name.isEmpty()) {
            throw ApiException.badRequest("Tag name is required");
        }
        return name;
    }

    static String normalizeName(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().replaceAll("\\s+", " ");
    }
}
