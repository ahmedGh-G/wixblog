package com.tech.wixblog.content.repository;

import com.tech.wixblog.content.domain.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface TagRepository
        extends JpaRepository<Tag, UUID> {
    Optional<Tag> findBySlug (String slug);

    boolean existsByNameIgnoreCase (String name);

    boolean existsBySlug (String slug);

    List<Tag> findTop20ByNameContainingIgnoreCaseOrderByNameAsc (
            String query
                                                                );

    @Query("""
            SELECT t
            FROM Tag t
            WHERE
                LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%'))
                OR
                LOWER(t.slug) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY t.name ASC
            """)
    Page<Tag> searchTags (
            @Param("query") String query,
            Pageable pageable
                         );

    void deleteBySlug (String slug);

    // Batch lookup signature targeting bulk set queries optimization
    List<Tag> findAllBySlugIn (Collection<String> slugs);

    boolean existsBySlugAndIdNot (String slug, UUID id);

    Optional<Tag> findByNameIgnoreCase (String name);

    List<Tag> findAllByActiveTrue ();

    List<Tag> findAllByIdInAndActiveTrue (Set<UUID
            > ids);

    Page<Tag> findAllByNameContainingIgnoreCaseAndActiveTrue (String tagName, Pageable pageable);

    Page<Tag> findAllByCategories_IdAndActiveTrue (UUID categoryId, Pageable pageable);
}

