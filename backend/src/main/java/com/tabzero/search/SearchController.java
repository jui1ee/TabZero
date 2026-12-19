package com.tabzero.search;

import com.tabzero.common.security.SecurityUtils;
import com.tabzero.common.web.PageResponse;
import com.tabzero.item.ItemService;
import com.tabzero.item.LibraryQuery;
import com.tabzero.item.LibraryQueryParams;
import com.tabzero.item.LibrarySort;
import com.tabzero.item.dto.ItemListItemResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Global library search. Reuses the user-scoped library query with relevance sorting. */
@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final ItemService itemService;

    public SearchController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public PageResponse<ItemListItemResponse> search(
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
        LibraryQuery query = LibraryQueryParams.toQuery(
                q, status, source, type, tag, collectionId, starred, archived, from, to,
                sort, LibrarySort.RELEVANCE);
        Pageable pageable = LibraryQueryParams.toPageable(page, size);
        return PageResponse.from(itemService.list(SecurityUtils.currentUserId(), query, pageable));
    }
}
