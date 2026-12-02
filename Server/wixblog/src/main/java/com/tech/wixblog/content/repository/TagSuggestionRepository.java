package com.tech.wixblog.content.repository;

import com.tech.wixblog.content.domain.TagSuggestion;
import com.tech.wixblog.content.domain.TagSuggestionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TagSuggestionRepository
        extends JpaRepository<TagSuggestion, UUID> {
    Page<TagSuggestion> findAllByStatus (
            TagSuggestionStatus status,
            Pageable pageable
                                        );

    Page<TagSuggestion> findAllByAuthorId (
            Long authorId,
            Pageable pageable
                                          );

    boolean existsByNameIgnoreCaseAndStatus (
            String name,
            TagSuggestionStatus status
                                            );

    boolean existsByNameIgnoreCaseAndCategory_IdAndStatus (@NotBlank @Size(max = 60) String name,
                                                           UUID id,
                                                           TagSuggestionStatus tagSuggestionStatus);
}