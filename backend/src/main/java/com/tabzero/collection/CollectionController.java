package com.tabzero.collection;

import com.tabzero.collection.dto.CollectionRequest;
import com.tabzero.collection.dto.CollectionResponse;
import com.tabzero.common.security.SecurityUtils;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/collections")
public class CollectionController {

    private final CollectionService collectionService;

    public CollectionController(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @GetMapping
    public List<CollectionResponse> list() {
        return collectionService.list(SecurityUtils.currentUserId());
    }

    @GetMapping("/{id}")
    public CollectionResponse get(@PathVariable UUID id) {
        return collectionService.get(SecurityUtils.currentUserId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionResponse create(@Valid @RequestBody CollectionRequest request) {
        return collectionService.create(SecurityUtils.currentUserId(), request);
    }

    @PatchMapping("/{id}")
    public CollectionResponse update(
            @PathVariable UUID id, @Valid @RequestBody CollectionRequest request) {
        return collectionService.update(SecurityUtils.currentUserId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        collectionService.delete(SecurityUtils.currentUserId(), id);
    }
}
