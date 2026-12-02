package com.tech.wixblog.content.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.domain.Tag;
import com.tech.wixblog.content.dto.StoryCreateRequest;
import com.tech.wixblog.content.dto.StoryResponse;
import com.tech.wixblog.content.dto.StoryUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface StoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "editDraft", ignore = true)
    @Mapping(target = "scheduledAt", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "featured", ignore = true)
    @Mapping(target = "archivedAt", ignore = true)
    @Mapping(target = "readingTimeMinutes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(
            target = "allowComments",
            expression = "java(request.allowComments() == null || request.allowComments())"
    )
    Story toEntity (StoryCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "editDraft", ignore = true)
    @Mapping(target = "scheduledAt", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "featured", ignore = true)
    @Mapping(target = "archivedAt", ignore = true)
    @Mapping(target = "readingTimeMinutes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(
            target = "allowComments",
            expression = "java(request.allowComments() == null || request.allowComments())"
    )
    void updateEntity (
            StoryUpdateRequest request,
            @MappingTarget Story story
                   );

    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "authorUsername", source = "author.username")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(
            target = "tagIds",
            expression = "java(mapTagIds(story))"
    )
    StoryResponse toResponse (Story story);

    default List<UUID> mapTagIds (Story story) {
        if (story.getTags() == null) {
            return List.of();
        }
        return story.getTags()
                .stream()
                .map(Tag::getId)
                .toList();
    }

    default JsonNode mapContent (Map<String, Object> content) {
        if (content == null) {
            return null;
        }
        return new ObjectMapper().valueToTree(content);
    }

    default Object mapContentNode (JsonNode contentNode) {
        if (contentNode == null) {
            return null;
        }
        // Converts the internal JsonNode representation into a standard Java Map/List structure
        return new ObjectMapper().convertValue(contentNode, Object.class);
    }
}