package com.tech.wixblog.social.dto;

import java.time.Instant;
import java.util.UUID;

public record ReactionResponse(
        UUID id,
        UUID targetId,
        Long userId,
        String reactionCode,
        String reactionLabel,
        Instant createdAt
) {
}
