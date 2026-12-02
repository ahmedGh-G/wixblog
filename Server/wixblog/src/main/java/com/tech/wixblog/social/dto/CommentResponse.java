package com.tech.wixblog.social.dto;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(
        UUID id,
        UUID storyId,
        UUID parentCommentId,
        Long authorId,
        String authorUsername,
        String content,
        Instant createdAt,
        Instant updatedAt
) {
}