package com.tabzero.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/** Request to save a URL. Only {@code url} is required; organisation can happen later. */
public record SaveItemRequest(
        @NotBlank @Size(max = 2048) String url,
        @Size(max = 500) String title,
        @Size(max = 10_000) String note,
        @Size(max = 25) List<@Size(max = 50) String> tags,
        UUID collectionId,
        String source) {
}
