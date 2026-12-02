package org.ppke.itk.rugbyscoretracker.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Stable JSON shape for paginated results: { content, page, limit, totalElements, totalPages }. */
public record PageResponse<T>(
        List<T> content,
        int page,
        int limit,
        long totalElements,
        int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
