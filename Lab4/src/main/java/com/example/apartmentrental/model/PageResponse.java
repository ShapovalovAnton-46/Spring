package com.example.apartmentrental.model;

import java.util.List;

/** Standard page envelope returned by the REST API. Page numbering starts at zero. */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public PageResponse {
        content = List.copyOf(content);
    }

    public static <T> PageResponse<T> of(List<T> allItems, int page, int size) {
        int totalPages = allItems.isEmpty() ? 0 : (int) Math.ceil((double) allItems.size() / size);
        long requestedStart = (long) page * size;
        int from = (int) Math.min(requestedStart, allItems.size());
        int to = Math.min(from + size, allItems.size());
        return new PageResponse<>(allItems.subList(from, to), page, size,
                allItems.size(), totalPages, page == 0, totalPages == 0 || page >= totalPages - 1);
    }
}
