package com.tech.wixblog.content.dto;

import com.tech.wixblog.content.domain.TagSuggestionStatus;

import java.time.Instant;
import java.util.UUID;

public record TagSuggestionResponse(
        UUID id,
        String name,
        String description,
        TagSuggestionStatus status,
        Long authorId,
        String authorUsername,
        UUID categoryId,
        String categoryName,
        Long reviewerId,
        String reviewerUsername,
        Instant reviewedAt,
        String reviewFeedback,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {
}