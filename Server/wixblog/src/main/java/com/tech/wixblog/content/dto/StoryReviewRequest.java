package com.tech.wixblog.content.dto;

import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Used by administrators to approve or reject a story submission/edit.
 * publishAt is meaningful only when approving an initial publication.
 * Null publishAt means publish immediately; a future value means schedule.
 */
public record StoryReviewRequest(
        @Size(max = 1000) String feedback,
        Instant publishAt
) {
}
