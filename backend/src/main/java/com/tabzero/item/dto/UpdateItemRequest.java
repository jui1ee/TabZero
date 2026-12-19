package com.tabzero.item.dto;

import com.tabzero.item.ReadingStatus;
import jakarta.validation.constraints.Size;

/** Partial update of an item. Non-null fields are applied; others are left unchanged. */
public record UpdateItemRequest(
        @Size(max = 500) String title,
        @Size(max = 2000) String description,
        @Size(max = 10_000) String note,
        ReadingStatus readingStatus) {
}
