package com.tech.wixblog.social.dto;

public record StoryQueryParameters(
        String search,           // Global fuzzy text search across title, subtitle, and content
        StoryFilterCriteria filter
) {
}