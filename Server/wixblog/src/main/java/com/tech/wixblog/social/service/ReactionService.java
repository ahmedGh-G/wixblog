package com.tech.wixblog.social.service;

import com.tech.wixblog.social.domain.Comment;
import com.tech.wixblog.social.domain.CommentReaction;
import com.tech.wixblog.social.domain.ReactionType;
import com.tech.wixblog.social.domain.StoryReaction;
import com.tech.wixblog.social.dto.ReactionRequest;
import com.tech.wixblog.social.dto.ReactionResponse;
import com.tech.wixblog.social.mapper.ReactionMapper;
import com.tech.wixblog.social.repository.CommentReactionRepository;
import com.tech.wixblog.social.repository.CommentRepository;
import com.tech.wixblog.social.repository.ReactionTypeRepository;
import com.tech.wixblog.social.repository.StoryReactionRepository;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.repository.StoryRepository;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReactionService {
    private final StoryReactionRepository storyReactionRepository;
    private final CommentReactionRepository commentReactionRepository;
    private final ReactionTypeRepository reactionTypeRepository;
    private final CommentRepository commentRepository;
    private final StoryRepository storyRepository;
    private final UserRepository userRepository;
    private final ReactionMapper reactionMapper;

    @Transactional
    public ReactionResponse reactToStory (
            UUID storyId,
            Long currentUserId,
            ReactionRequest request
                                         ) {
        User user = getUser(currentUserId);
        ReactionType reactionType = getActiveReactionType(
                request.reactionCode()
                                                          );
        Story story = getStory(storyId);
        StoryReaction reaction = storyReactionRepository
                .findByUser_IdAndStory_Id(currentUserId, storyId)
                .orElseGet(() -> new StoryReaction(
                        user,
                        story,
                        reactionType
                ));
        reaction.changeReactionType(reactionType);
        StoryReaction saved = storyReactionRepository.save(reaction);
        return reactionMapper.toStoryResponse(saved);
    }

    @Transactional
    public void removeStoryReaction (
            UUID storyId,
            Long currentUserId
                                    ) {
        storyReactionRepository.deleteByUser_IdAndStory_Id(
                currentUserId,
                storyId
                                                        );
    }

    @Transactional
    public ReactionResponse reactToComment (
            UUID commentId,
            Long currentUserId,
            ReactionRequest request
                                           ) {
        User user = getUser(currentUserId);
        Comment comment = getComment(commentId);
        ReactionType reactionType = getActiveReactionType(
                request.reactionCode()
                                                          );
        CommentReaction reaction = commentReactionRepository
                .findByUser_IdAndComment_Id(currentUserId, commentId)
                .orElseGet(() -> new CommentReaction(
                        user,
                        comment,
                        reactionType
                ));
        reaction.changeReactionType(reactionType);
        CommentReaction saved = commentReactionRepository.save(reaction);
        return reactionMapper.toCommentResponse(saved);
    }

    @Transactional
    public void removeCommentReaction (
            UUID commentId,
            Long currentUserId
                                      ) {
        commentReactionRepository.deleteByUser_IdAndComment_Id(
                currentUserId,
                commentId
                                                               );
    }

    private User getUser (Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                                     new EntityNotFoundException("User not found.")
                            );
    }

    private Story getStory (UUID storyId) {
        return storyRepository.findById(storyId)
                .orElseThrow(() -> new EntityNotFoundException("Story not found."));
    }

    private Comment getComment (UUID commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() ->
                                     new EntityNotFoundException("Comment not found.")
                            );
    }

    private ReactionType getActiveReactionType (String code) {
        return reactionTypeRepository
                .findByCodeAndActiveTrue(code.trim().toUpperCase())
                .orElseThrow(() ->
                                     new EntityNotFoundException(
                                             "Active reaction type not found."
                                     )
                            );
    }
}