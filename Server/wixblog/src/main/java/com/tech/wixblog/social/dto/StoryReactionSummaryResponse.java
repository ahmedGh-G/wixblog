package com.tech.wixblog.social.dto;

import java.util.List;
import java.util.UUID;

public record StoryReactionSummaryResponse(
        UUID storyId,
        long totalReactions,
        UUID currentUserReactionTypeId,
        List<ReactionCountResponse> reactions
) {
}