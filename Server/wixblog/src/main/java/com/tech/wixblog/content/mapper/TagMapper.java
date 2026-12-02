package com.tech.wixblog.content.mapper;

import com.tech.wixblog.content.domain.Category;
import com.tech.wixblog.content.domain.Tag;
import com.tech.wixblog.content.dto.TagRequest;
import com.tech.wixblog.content.dto.TagResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface TagMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(
            target = "active",
            expression = "java(request.active() == null || request.active())"
    )
    Tag toEntity (TagRequest request);

    @Mapping(
            target = "categoryIds",
            expression = "java(mapCategoryIds(tag))"
    )
    TagResponse toResponse (Tag tag);

    default List<UUID> mapCategoryIds (Tag tag) {
        if (tag.getCategories() == null) {
            return List.of();
        }
        return tag.getCategories()
                .stream()
                .map(Category::getId)
                .toList();
    }
}