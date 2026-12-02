package com.tech.wixblog.social.dto;

import java.time.Instant;
import java.util.UUID;

public record BookmarkResponse(
        UUID id,
        UUID storyId,
        Instant bookmarkedAt
) {
}