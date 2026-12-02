package com.tech.wixblog.content.dto;

import com.tech.wixblog.content.domain.StorySearchSort;

import java.util.UUID;

/**
 * The parameters of a story search.
 * <p>
 * Every field is optional: a search with no criteria is a plain listing of
 * published stories. The compact constructor normalises the values so that the
 * service never has to null-check them.
 */
public record StorySearchRequest(
        String q,
        UUID categoryId,
        String tag,
        Integer page,
        Integer size,
        String sort
) {
    public StorySearchRequest {
        if (page == null || page < 0) {
            page = 0;
        }
        if (size == null || size < 1) {
            size = 20;
        }
        if (size > 100) {
            size = 100;
        }
        if (q != null) {
            q = q.trim();
        }
        if (tag != null) {
            tag = tag.trim();
        }
        if (sort == null || sort.isBlank()) {
            sort = StorySearchSort.LATEST.name();
        }
    }

    /**
     * The sort order this request asks for.
     * <p>
     * Parsed here so that an unsupported value is rejected while the request is
     * still a request, rather than after a query has been built.
     */
    public StorySearchSort sortOrder () {
        return StorySearchSort.from(sort);
    }

    /**
     * The page to read, zero-based.
     */
    public int pageIndex () {
        return page == null ? 0 : page;
    }

    /**
     * How many results to return.
     */
    public int pageSize () {
        return size == null ? 20 : size;
    }
}