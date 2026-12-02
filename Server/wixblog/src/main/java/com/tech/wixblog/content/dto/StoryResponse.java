package com.tech.wixblog.content.dto;

import com.tech.wixblog.content.domain.StoryStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StoryResponse(
        UUID id,
        String title,
        String subtitle,
        String slug,
        String excerpt,
        Object content,
        StoryStatus status,
        UUID coverMediaAssetId,
        Long authorId,
        String authorUsername,
        UUID categoryId,
        String categoryName,
        List<UUID> tagIds,
        Integer readingTimeMinutes,
        boolean allowComments,
        boolean featured,
        Instant scheduledAt,
        Instant publishedAt,
        Instant archivedAt,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {
}