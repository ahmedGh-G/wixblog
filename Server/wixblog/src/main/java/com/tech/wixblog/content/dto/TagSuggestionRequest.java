package com.tech.wixblog.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record TagSuggestionRequest(
        @NotBlank
        @Size(max = 60)
        String name,
        @Size(max = 300)
        String description,
        @NotNull
        UUID categoryId
) {
}