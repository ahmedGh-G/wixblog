package com.tech.wixblog.social.mapper;

import com.tech.wixblog.social.domain.Comment;
import com.tech.wixblog.social.dto.CommentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface CommentMapper {
    @Mapping(target = "storyId", source = "story.id")
    @Mapping(target = "parentCommentId", source = "parentComment.id")
    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "authorUsername", source = "author.username")
    CommentResponse toResponse (Comment comment);
}