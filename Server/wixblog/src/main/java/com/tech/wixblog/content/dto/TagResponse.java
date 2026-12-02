package com.tech.wixblog.content.dto;

import java.util.List;
import java.util.UUID;

public record TagResponse(
        UUID id,
        String name,
        String slug,
        boolean active,
        List<UUID> categoryIds
) {
}