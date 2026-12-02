package com.tech.wixblog.content.dto;

import com.tech.wixblog.content.domain.ReviewDecision;
import com.tech.wixblog.content.domain.ReviewTargetType;

import java.time.Instant;
import java.util.UUID;

public record StoryReviewResponse(
        UUID id,
        UUID storyId,
        UUID editDraftId,
        ReviewTargetType targetType,
        ReviewDecision decision,
        String feedback,
        Long reviewerId,
        String reviewerUsername,
        Instant reviewedAt,
        Instant createdAt
) {
}