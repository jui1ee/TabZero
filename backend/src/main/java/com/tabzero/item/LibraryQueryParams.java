package com.tabzero.item;

import com.tabzero.common.error.ApiException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.util.StringUtils;

/** Parses raw request parameters into a safe {@link LibraryQuery} and {@link Pageable}. */
public final class LibraryQueryParams {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private LibraryQueryParams() {
    }

    public static LibraryQuery toQuery(
            String q, String status, String source, String type, String tagId, String collectionId,
            Boolean starred, Boolean archived, String from, String to, String sort,
            LibrarySort defaultSort) {
        return new LibraryQuery(
                StringUtils.hasText(q) ? q.trim() : null,
                parseStatus(status),
                parseSource(source),
                StringUtils.hasText(type) ? type.trim() : null,
                parseUuid(tagId, "tag"),
                parseUuid(collectionId, "collectionId"),
                starred,
                archived,
                parseInstant(from, "from"),
                parseInstant(to, "to"),
                parseSort(sort, defaultSort));
    }

    public static Pageable toPageable(Integer page, Integer size) {
        int p = page == null || page < 0 ? 0 : page;
        int s = size == null || size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        return PageRequest.of(p, s);
    }

    public static ReadingStatus parseStatus(String value) {
        return parseEnum(ReadingStatus.class, value);
    }

    public static SourceSurface parseSource(String value) {
        return parseEnum(SourceSurface.class, value);
    }

    public static LibrarySort parseSort(String value, LibrarySort fallback) {
        LibrarySort parsed = parseEnum(LibrarySort.class, value);
        return parsed != null ? parsed : fallback;
    }

    public static UUID parseUuid(String value, String field) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return UUID.fromString(value.trim());
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("Invalid " + field);
        }
    }

    public static Instant parseInstant(String value, String field) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Instant.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw ApiException.badRequest("Invalid " + field + " (expected ISO-8601 timestamp)");
        }
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
