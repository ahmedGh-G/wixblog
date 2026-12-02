package com.tech.wixblog.social.dto;

import java.util.UUID;

public record ReactionTypeResponse(
        UUID id,
        String code,
        String label,
        Integer displayOrder,
        boolean active
) {
}