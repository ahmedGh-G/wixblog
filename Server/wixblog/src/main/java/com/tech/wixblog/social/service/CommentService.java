package com.tech.wixblog.social.service;

import com.tech.wixblog.common.exception.InvalidRequestException;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.domain.StoryStatus;
import com.tech.wixblog.content.repository.StoryRepository;
import com.tech.wixblog.social.domain.Comment;
import com.tech.wixblog.social.dto.CommentResponse;
import com.tech.wixblog.social.dto.CreateCommentRequest;
import com.tech.wixblog.social.dto.UpdateCommentRequest;
import com.tech.wixblog.social.mapper.CommentMapper;
import com.tech.wixblog.social.repository.CommentRepository;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;
    private final StoryRepository storyRepository;

    @Transactional
    public CommentResponse createComment (
            UUID storyId,
            CreateCommentRequest request, Long userId
                                         ) {
        User author = userRepository.findById(userId).orElseThrow(
                () -> new EntityNotFoundException("User not found"));
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() ->
                                     new EntityNotFoundException("Story not found"));
        if (story.getStatus() != StoryStatus.PUBLISHED) {
            throw new InvalidRequestException(
                    "Comments are only allowed on published stories"
            );
        }
        if (!story.isAllowComments()) {
            throw new InvalidRequestException(
                    "Comments are disabled for this story"
            );
        }
        Comment parentComment = null;
        if (request.parentCommentId() != null) {
            parentComment = commentRepository
                    .findById(request.parentCommentId())
                    .orElseThrow(() ->
                                         new EntityNotFoundException("Parent comment not found"));
            if (!parentComment.getStory().getId().equals(storyId)) {
                throw new InvalidRequestException(
                        "The parent comment belongs to another story"
                );
            }
        }
        Comment comment = new Comment(
                request.content(),
                story,
                author,
                parentComment
        );
        Comment savedComment = commentRepository.save(comment);
        return commentMapper.toResponse(savedComment);
    }

    @Transactional
    public CommentResponse updateComment (
            UUID commentId,
            Long currentUserId,
            UpdateCommentRequest request
                                         ) {
        Comment comment = getComment(commentId);
        verifyOwnership(comment, currentUserId);
        comment.updateContent(request.content());
        return commentMapper.toResponse(comment);
    }

    @Transactional
    public void deleteComment (
            UUID commentId,
            Long currentUserId
                              ) {
        Comment comment = getComment(commentId);
        verifyOwnership(comment, currentUserId);
        // Hibernate cascades removal to all descendants.
        commentRepository.delete(comment);
    }

    public Page<CommentResponse> getStoryComments (
            UUID storyId,
            Pageable pageable
                                                  ) {
        return commentRepository
                .findAllByStoryIdAndParentCommentIsNull(storyId, pageable)
                .map(commentMapper::toResponse);
    }

    public Page<CommentResponse> getReplies (
            UUID commentId,
            Pageable pageable
                                            ) {
        // Ensure the parent comment exists.
        getComment(commentId);
        return commentRepository
                .findAllByParentComment_Id(commentId, pageable)
                .map(commentMapper::toResponse);
    }

    private User getUser (Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                                     new EntityNotFoundException("User not found.")
                            );
    }

    private Comment getComment (UUID commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() ->
                                     new EntityNotFoundException("Comment not found.")
                            );
    }

    private void verifyOwnership (
            Comment comment,
            Long currentUserId
                                 ) {
        if (!comment.getAuthor().getId().equals(currentUserId)) {
            throw new AccessDeniedException(
                    "You are not allowed to modify this comment."
            );
        }
    }
}
