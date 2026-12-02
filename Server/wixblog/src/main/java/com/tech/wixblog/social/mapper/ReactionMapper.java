package com.tech.wixblog.social.mapper;

import com.tech.wixblog.social.domain.CommentReaction;
import com.tech.wixblog.social.domain.ReactionType;
import com.tech.wixblog.social.domain.StoryReaction;
import com.tech.wixblog.social.dto.ReactionResponse;
import com.tech.wixblog.social.dto.ReactionTypeRequest;
import com.tech.wixblog.social.dto.ReactionTypeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ReactionMapper {
    @Mapping(target = "targetId", source = "story.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "reactionCode", source = "reactionType.code")
    @Mapping(target = "reactionLabel", source = "reactionType.label")
    ReactionResponse toStoryResponse (StoryReaction reaction);

    @Mapping(target = "targetId", source = "comment.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "reactionCode", source = "reactionType.code")
    @Mapping(target = "reactionLabel", source = "reactionType.label")
    ReactionResponse toCommentResponse (CommentReaction reaction);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    ReactionType toEntity (ReactionTypeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity (
            ReactionTypeRequest request,
            @MappingTarget ReactionType reactionType
                      );

    ReactionTypeResponse toResponse (ReactionType reactionType);

    ReactionTypeResponse toTypeResponse (ReactionType reactionType);
}
