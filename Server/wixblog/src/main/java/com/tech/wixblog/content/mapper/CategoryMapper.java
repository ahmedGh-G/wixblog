package com.tech.wixblog.content.mapper;

import com.tech.wixblog.content.domain.Category;
import com.tech.wixblog.content.dto.CategoryRequest;
import com.tech.wixblog.content.dto.CategoryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface CategoryMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(
            target = "active",
            expression = "java(request.active() == null || request.active())"
    )
    Category toEntity (CategoryRequest request);

    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    CategoryResponse toResponse (Category category);
}