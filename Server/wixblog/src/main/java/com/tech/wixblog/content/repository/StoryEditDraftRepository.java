package com.tech.wixblog.content.repository;

import com.tech.wixblog.content.domain.StoryEditDraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface StoryEditDraftRepository
        extends JpaRepository<StoryEditDraft, UUID> {
    Optional<StoryEditDraft> findByStoryId (UUID storyId);

    boolean existsByStoryId (UUID storyId);

    @Query(
            value = "SELECT EXISTS (SELECT 1 FROM story_edit_drafts WHERE content::text LIKE CONCAT('%', :url, '%'))",
            nativeQuery = true
    )
    boolean existsByContentContainingUrl (@Param("url") String url);

    boolean existsByTags_IdAndCategory_Id (UUID tagId, UUID categoryId);
}