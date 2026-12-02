package com.tech.wixblog.social.dto;

import com.tech.wixblog.social.domain.FollowStatus;

import java.time.Instant;
import java.util.UUID;

public record FollowResponse(
        UUID id,
        Long followerId,
        String followerUsername,
        Long followingId,
        String followingUsername,
        FollowStatus status,
        Instant requestedAt,
        Instant respondedAt
) {
}
