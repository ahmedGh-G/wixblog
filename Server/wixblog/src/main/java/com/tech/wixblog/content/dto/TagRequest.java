package com.tech.wixblog.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record TagRequest(
        @NotBlank
        @Size(max = 60)
        String name,
        @Size(max = 80)
        String slug,
        Boolean active,
        @NotNull
        @Size(min = 1)
        Set<UUID> categoryIds
) {
}