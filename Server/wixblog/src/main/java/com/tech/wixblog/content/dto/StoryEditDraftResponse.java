package com.tech.wixblog.content.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StoryEditDraftResponse(
        UUID id,
        UUID storyId,
        String title,
        String subtitle,
        String slug,
        String excerpt,
        JsonNode content,
        UUID coverMediaAssetId,
        UUID categoryId,
        List<UUID> tagIds,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {
}