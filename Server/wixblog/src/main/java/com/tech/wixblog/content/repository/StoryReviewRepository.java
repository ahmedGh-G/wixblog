package com.tech.wixblog.content.repository;

import com.tech.wixblog.content.domain.ReviewTargetType;
import com.tech.wixblog.content.domain.StoryReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StoryReviewRepository
        extends JpaRepository<StoryReview, UUID> {
    List<StoryReview> findAllByStoryIdOrderByReviewedAtDesc (
            UUID storyId
                                                            );

    List<StoryReview> findAllByStoryIdAndTargetTypeOrderByReviewedAtDesc (
            UUID storyId,
            ReviewTargetType targetType
                                                                         );

    List<StoryReview> findAllByReviewerIdOrderByReviewedAtDesc (
            Long reviewerId
                                                               );
}