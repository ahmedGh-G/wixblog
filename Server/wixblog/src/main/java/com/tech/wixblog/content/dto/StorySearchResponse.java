package com.tech.wixblog.content.dto;

import com.tech.wixblog.content.domain.StoryStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * One row of a story search result.
 * <p>
 * Deliberately smaller than {@link StoryResponse}: a result list carries twenty
 * rows, and shipping the whole editor.js document for each of them would make the
 * page an order of magnitude larger than the reader needs.
 */
public record StorySearchResponse(
        UUID id,
        String title,
        String subtitle,
        String excerpt,
        String slug,
        UUID coverMediaAssetId,
        Long authorId,
        String authorUsername,
        UUID categoryId,
        String categoryName,
        List<UUID> tagIds,
        StoryStatus status,
        Integer readingTimeMinutes,
        Instant publishedAt
) {
}