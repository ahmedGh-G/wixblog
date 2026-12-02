package com.tech.wixblog.social.repository;

import com.tech.wixblog.content.domain.Category;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.domain.Tag;
import com.tech.wixblog.social.dto.StoryFilterCriteria;
import com.tech.wixblog.social.dto.StoryQueryParameters;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class StorySpecification {
    public static Specification<Story> filterByCriteria (StoryQueryParameters criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // Ensure distinct rows if filtering over collections/tables that duplicate records
            if (query != null) {
                query.distinct(true);
            }
            // 1. Global Fuzzy Search Handler
            if (StringUtils.hasText(criteria.search())) {
                predicates.add(buildGlobalSearchPredicate(root, cb, criteria.search()));
            }
            // 2. Advanced Filtering Options
            if (criteria.filter() != null) {
                predicates.add(buildAdvancedFilterPredicate(root, cb, criteria.filter()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Predicate buildGlobalSearchPredicate (Root<Story> root,
                                                         CriteriaBuilder cb,
                                                         String keyword) {
        String pattern = "%" + keyword.toLowerCase() + "%";
        return cb.or(
                cb.like(cb.lower(root.get("title")), pattern),
                cb.like(cb.lower(root.get("subtitle")), pattern)
                    );
    }

    private static Predicate buildAdvancedFilterPredicate (Root<Story> root,
                                                           CriteriaBuilder cb,
                                                           StoryFilterCriteria filters) {
        List<Predicate> filterPredicates = new ArrayList<>();
        // Lifecycle state status filter
        if (filters.status() != null) {
            filterPredicates.add(cb.equal(root.get("status"), filters.status()));
        }
        // Author assignment ID filter
        if (filters.authorId() != null) {
            filterPredicates.add(cb.equal(root.get("author").get("id"), filters.authorId()));
        }
        // Feature flag filter
        if (filters.featured() != null) {
            filterPredicates.add(cb.equal(root.get("featured"), filters.featured()));
        }
        // ManyToOne Category slug path match
        if (StringUtils.hasText(filters.categorySlug())) {
            Join<Story, Category> categoryJoin = root.join("category", JoinType.INNER);
            filterPredicates.add(cb.like(cb.lower(categoryJoin.get("slug")),
                                         "%" + filters.categorySlug().toLowerCase() + "%"));
        }
        // ManyToMany Tags collections lookup array match
        if (!CollectionUtils.isEmpty(filters.tagSlugs())) {
            Join<Story, Tag> tagJoin = root.join("tags", JoinType.INNER);
            Set<String> lowerCaseTags = new java.util.HashSet<>();
            for (String tag : filters.tagSlugs()) {
                if (StringUtils.hasText(tag)) {
                    lowerCaseTags.add(tag.toLowerCase());
                }
            }
            if (!lowerCaseTags.isEmpty()) {
                filterPredicates.add(tagJoin.get("slug").in(lowerCaseTags));
            }
        }
        // Instant range boundaries checks utilizing LocalDate boundaries conversion rules
        if (filters.publishedFrom() != null) {
            java.time.Instant startInstant = filters.publishedFrom()
                    .atStartOfDay(java.time.ZoneOffset.UTC)
                    .toInstant();
            filterPredicates.add(cb.greaterThanOrEqualTo(root.get("publishedAt"), startInstant));
        }
        if (filters.publishedTo() != null) {
            java.time.Instant endInstant = filters.publishedTo()
                    .atTime(java.time.LocalTime.MAX)
                    .atZone(java.time.ZoneOffset.UTC)
                    .toInstant();
            filterPredicates.add(cb.lessThanOrEqualTo(root.get("publishedAt"), endInstant));
        }
        return cb.and(filterPredicates.toArray(new Predicate[0]));
    }
}
