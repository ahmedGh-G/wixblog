package com.tech.wixblog.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public record StoryCreateRequest(
        @NotBlank
        @Size(max = 150)
        String title,
        @Size(max = 200)
        String subtitle,
        @Size(max = 200)
        String slug,
        @Size(max = 500)
        String excerpt,
        @NotNull
        Map<String, Object> content,
        @NotNull
        UUID coverMediaAssetId,
        @NotNull
        UUID categoryId,
        @Size(max = 5, message = "A story cannot have more than 5 tags")
        Set<UUID> tagIds,
        Boolean allowComments
) {
}