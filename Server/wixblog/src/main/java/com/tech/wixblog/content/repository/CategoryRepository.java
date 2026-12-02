package com.tech.wixblog.content.repository;

import com.tech.wixblog.content.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository
        extends JpaRepository<Category, UUID> {
    boolean existsByNameIgnoreCase (String name);

    boolean existsBySlug (String slug);

    boolean existsBySlugAndIdNot (String slug, UUID id);

    Optional<Category> findBySlug (String slug);

    List<Category> findAllByActiveTrue ();
}