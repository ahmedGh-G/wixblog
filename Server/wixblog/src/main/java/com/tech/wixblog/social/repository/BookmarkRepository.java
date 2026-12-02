package com.tech.wixblog.social.repository;

import com.tech.wixblog.social.domain.Bookmark;
import com.tech.wixblog.content.domain.Story;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BookmarkRepository
        extends JpaRepository<Bookmark, UUID> {
    Optional<Bookmark> findByUser_IdAndStory_Id (
            Long userId,
            UUID storyId
                                               );

    boolean existsByUser_IdAndStory_Id (
            Long userId,
            UUID storyId
                                      );

    Page<Bookmark> findAllByUser_IdOrderByCreatedAtDesc (
            Long userId,
            Pageable pageable
                                                        );

    void deleteByUser_IdAndStory_Id (
            Long userId,
            UUID storyId
                                   );
}