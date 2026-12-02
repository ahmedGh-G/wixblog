package com.tech.wixblog.social.repository;

import com.tech.wixblog.social.domain.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CommentRepository
        extends JpaRepository<Comment, UUID> {
    Page<Comment> findAllByParentComment_Id (
            UUID parentCommentId,
            Pageable pageable
                                            );

    Page<Comment> findAllByStoryIdAndParentCommentIsNull (
            UUID storyId,
            Pageable pageable
                                                         );

    Optional<Comment> findByIdAndAuthorId (
            UUID commentId,
            UUID authorId
                                          );

    Optional<Comment> findByIdAndStoryId (
            UUID commentId,
            UUID storyId
                                         );

    boolean existsByStoryId (UUID storyId);
}
