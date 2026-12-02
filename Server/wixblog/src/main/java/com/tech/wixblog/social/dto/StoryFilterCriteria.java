package com.tech.wixblog.social.dto;

import com.tech.wixblog.content.domain.StoryStatus;

import java.time.LocalDate;
import java.util.Set;

public record StoryFilterCriteria(
        StoryStatus status,
        Long authorId,
        String categorySlug,
        Set<String> tagSlugs,
        Boolean featured,
        LocalDate publishedFrom,
        LocalDate publishedTo
) {
}