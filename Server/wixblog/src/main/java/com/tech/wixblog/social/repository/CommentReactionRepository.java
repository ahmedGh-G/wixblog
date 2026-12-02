package com.tech.wixblog.social.repository;

import com.tech.wixblog.social.domain.CommentReaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CommentReactionRepository
        extends JpaRepository<CommentReaction, UUID> {
    Optional<CommentReaction> findByUser_IdAndComment_Id (
            Long userId,
            UUID commentId
                                                        );

    long countByComment_IdAndReactionType_Code (
            UUID commentId,
            String reactionCode
                                               );

    void deleteByUser_IdAndComment_Id (
            Long userId,
            UUID commentId
                                      );
}