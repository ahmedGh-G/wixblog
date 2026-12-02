package com.tech.wixblog.social.dto;

import java.util.UUID;

public record ReactionCountResponse(
        UUID reactionTypeId,
        String code,
        String label,
        long count
) {
}