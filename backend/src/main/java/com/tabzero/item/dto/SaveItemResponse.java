package com.tabzero.item.dto;

/** Result of a save: the (new or pre-existing) item plus whether it was a duplicate. */
public record SaveItemResponse(boolean duplicate, ItemDetailResponse item) {
}
