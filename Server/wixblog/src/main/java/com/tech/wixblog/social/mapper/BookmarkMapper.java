package com.tech.wixblog.social.mapper;

import com.tech.wixblog.social.domain.Bookmark;
import com.tech.wixblog.social.dto.BookmarkResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface BookmarkMapper {
    @Mapping(target = "bookmarkedAt", source = "createdAt")
    @Mapping(target = "storyId", source = "story.id")
    BookmarkResponse toResponse (Bookmark bookmark);
}
