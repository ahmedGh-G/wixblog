package com.tech.wixblog.content.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record StoryUpdateRequest(
        @NotBlank
        @Size(max = 150)
        String title,
        @Size(max = 200)
        String subtitle,
        @NotBlank
        @Size(max = 200)
        String slug,
        @Size(max = 500)
        String excerpt,
        @NotNull
        JsonNode content,
        @NotNull
        UUID coverMediaAssetId,
        @NotNull
        UUID categoryId,
        @Size(max = 5)
        Set<@Positive UUID> tagIds,
        Boolean allowComments
) {
}