package com.tabzero.item;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Custom, user-scoped dynamic listing/search for the library. */
public interface SavedItemQueryRepository {

    Page<SavedItem> search(UUID userId, LibraryQuery query, Pageable pageable);
}
