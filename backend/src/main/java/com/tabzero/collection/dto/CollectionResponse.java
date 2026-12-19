package com.tabzero.collection.dto;

import com.tabzero.collection.Collection;
import java.time.Instant;
import java.util.UUID;

public record CollectionResponse(
        UUID id,
        String name,
        String description,
        Instant createdAt) {

    public static CollectionResponse from(Collection collection) {
        return new CollectionResponse(
                collection.getId(),
                collection.getName(),
                collection.getDescription(),
                collection.getCreatedAt());
    }
}
