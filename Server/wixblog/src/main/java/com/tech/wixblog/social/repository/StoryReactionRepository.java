package com.tech.wixblog.social.repository;

import com.tech.wixblog.social.domain.StoryReaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StoryReactionRepository
        extends JpaRepository<StoryReaction, UUID> {
    Optional<StoryReaction> findByUser_IdAndStory_Id (
            Long userId,
            UUID storyId
                                                  );

    long countByStory_IdAndReactionType_Code (
            UUID storyId,
            String reactionCode
                                             );

    void deleteByUser_IdAndStory_Id (
            Long userId,
            UUID storyId
                                    );
}