package com.tabzero.item;

import com.tabzero.common.security.SecurityUtils;
import com.tabzero.common.web.PageResponse;
import com.tabzero.item.dto.ItemDetailResponse;
import com.tabzero.item.dto.ItemListItemResponse;
import com.tabzero.item.dto.SaveItemRequest;
import com.tabzero.item.dto.SaveItemResponse;
import com.tabzero.item.dto.UpdateItemRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    public ResponseEntity<SaveItemResponse> save(@Valid @RequestBody SaveItemRequest request) {
        SaveItemResponse result = itemService.save(
                SecurityUtils.currentUserId(), request, SourceSurface.WEB);
        HttpStatus status = result.duplicate() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(result);
    }

    @GetMapping
    public PageResponse<ItemListItemResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String collectionId,
            @RequestParam(required = false) Boolean starred,
            @RequestParam(required = false) Boolean archived,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        // Default inbox/library view hides archived items unless explicitly requested.
        Boolean archivedFilter = archived != null ? archived : Boolean.FALSE;
        LibraryQuery query = LibraryQueryParams.toQuery(
                q, status, source, type, tag, collectionId, starred, archivedFilter, from, to,
                sort, LibrarySort.NEWEST);
        Pageable pageable = LibraryQueryParams.toPageable(page, size);
        return PageResponse.from(itemService.list(SecurityUtils.currentUserId(), query, pageable));
    }

    @GetMapping("/{id}")
    public ItemDetailResponse get(@PathVariable UUID id) {
        return itemService.getDetail(SecurityUtils.currentUserId(), id);
    }

    @PatchMapping("/{id}")
    public ItemDetailResponse update(
            @PathVariable UUID id, @Valid @RequestBody UpdateItemRequest request) {
        return itemService.update(SecurityUtils.currentUserId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        itemService.delete(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/archive")
    public ItemDetailResponse archive(@PathVariable UUID id) {
        return itemService.setArchived(SecurityUtils.currentUserId(), id, true);
    }

    @PostMapping("/{id}/restore")
    public ItemDetailResponse restore(@PathVariable UUID id) {
        return itemService.setArchived(SecurityUtils.currentUserId(), id, false);
    }

    @PostMapping("/{id}/star")
    public ItemDetailResponse star(@PathVariable UUID id) {
        return itemService.setStarred(SecurityUtils.currentUserId(), id, true);
    }

    @DeleteMapping("/{id}/star")
    public ItemDetailResponse unstar(@PathVariable UUID id) {
        return itemService.setStarred(SecurityUtils.currentUserId(), id, false);
    }

    @PostMapping("/{id}/retry-processing")
    public ItemDetailResponse retryProcessing(@PathVariable UUID id) {
        return itemService.retryProcessing(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/tags/{tagId}")
    public ItemDetailResponse addTag(@PathVariable UUID id, @PathVariable UUID tagId) {
        return itemService.addTag(SecurityUtils.currentUserId(), id, tagId);
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    public ItemDetailResponse removeTag(@PathVariable UUID id, @PathVariable UUID tagId) {
        return itemService.removeTag(SecurityUtils.currentUserId(), id, tagId);
    }

    @PostMapping("/{id}/collections/{collectionId}")
    public ItemDetailResponse addToCollection(
            @PathVariable UUID id, @PathVariable UUID collectionId) {
        return itemService.addToCollection(SecurityUtils.currentUserId(), id, collectionId);
    }

    @DeleteMapping("/{id}/collections/{collectionId}")
    public ItemDetailResponse removeFromCollection(
            @PathVariable UUID id, @PathVariable UUID collectionId) {
        return itemService.removeFromCollection(SecurityUtils.currentUserId(), id, collectionId);
    }
}
