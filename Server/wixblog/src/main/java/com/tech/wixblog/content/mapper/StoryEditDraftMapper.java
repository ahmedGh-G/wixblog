package com.tech.wixblog.content.mapper;

import com.tech.wixblog.content.domain.StoryEditDraft;
import com.tech.wixblog.content.domain.Tag;
import com.tech.wixblog.content.dto.StoryEditDraftResponse;
import com.tech.wixblog.content.dto.StoryUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface StoryEditDraftMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "story", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    StoryEditDraft toEntity (StoryUpdateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "story", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity (
            StoryUpdateRequest request,
            @MappingTarget StoryEditDraft draft
                      );

    @Mapping(target = "storyId", source = "story.id")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(
            target = "tagIds",
            expression = "java(mapTagIds(draft))"
    )
    StoryEditDraftResponse toResponse (StoryEditDraft draft);

    default List<UUID> mapTagIds (StoryEditDraft draft) {
        if (draft.getTags() == null) {
            return List.of();
        }
        return draft.getTags()
                .stream()
                .map(Tag::getId)
                .toList();
    }
}