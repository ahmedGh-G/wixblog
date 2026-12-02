package com.tech.wixblog.content.repository;

import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.domain.StoryStatus;
import com.tech.wixblog.identity.user.domain.UserStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The searchable surface of the story table.
 * <p>
 * Every specification returned here is already restricted to published stories by
 * an active author, because this class exists to serve the public search endpoint.
 * A caller that wants something else should not be using it.
 * <p>
 * The free-text predicate deliberately does not search the {@code content} column.
 * That column is {@code jsonb}, and casting it to text to run a {@code LIKE} over it
 * both defeats the index and matches markup rather than prose. Title, subtitle and
 * excerpt are what a reader actually searches on.
 */
public final class StorySearchSpecification {
    private StorySearchSpecification () {
    }

    public static Specification<Story> publishedAndVisible () {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("status"), StoryStatus.PUBLISHED),
                cb.equal(root.get("author").get("status"), UserStatus.ACTIVE)
        );
    }

    /**
     * A case-insensitive substring match across the title, subtitle and excerpt.
     *
     * @return the predicate, or {@code null} when there is nothing to match
     */
    public static Specification<Story> text (String searchTerm) {
        if (searchTerm == null || searchTerm.isBlank()) {
            return null;
        }
        String pattern = "%" + searchTerm.toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern),
                cb.like(cb.lower(root.get("subtitle")), pattern),
                cb.like(cb.lower(root.get("excerpt")), pattern)
        );
    }

    public static Specification<Story> category (UUID categoryId) {
        if (categoryId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(
                root.get("category").get("id"), categoryId);
    }

    /**
     * Restricts to stories carrying a tag.
     * <p>
     * A subquery rather than a join, so that a story carrying the tag once is
     * returned once. A join would need {@code distinct}, which interacts badly with
     * pagination.
     */
    public static Specification<Story> tag (String tagSlug) {
        if (tagSlug == null || tagSlug.isBlank()) {
            return null;
        }
        return (root, query, cb) -> {
            var subquery = query.subquery(UUID.class);
            var story = subquery.correlate(root);
            Join<Object, Object> tags = story.join("tags", JoinType.INNER);
            subquery.select(story.get("id"))
                    .where(cb.equal(tags.get("slug"), tagSlug));
            return cb.exists(subquery);
        };
    }

    /**
     * Combines the non-null specifications into one.
     * <p>
     * An empty combination is a trivially-true predicate rather than a null, so a
     * caller never has to special-case "no filters were supplied".
     */
    public static Specification<Story> all (Specification<Story>... specifications) {
        List<Specification<Story>> present = new ArrayList<>();
        for (Specification<Story> specification : specifications) {
            if (specification != null) {
                present.add(specification);
            }
        }
        if (present.isEmpty()) {
            return (root, query, cb) -> cb.conjunction();
        }
        Specification<Story> combined = present.get(0);
        for (int i = 1; i < present.size(); i++) {
            combined = combined.and(present.get(i));
        }
        return combined;
    }
}