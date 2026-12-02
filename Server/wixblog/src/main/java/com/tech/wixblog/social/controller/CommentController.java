package com.tech.wixblog.social.controller;

import com.tech.wixblog.identity.security.UserDetailsImpl;
import com.tech.wixblog.social.dto.CommentResponse;
import com.tech.wixblog.social.dto.CreateCommentRequest;
import com.tech.wixblog.social.dto.UpdateCommentRequest;
import com.tech.wixblog.social.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @PostMapping("/story/{storyId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse createComment (
            @PathVariable UUID storyId,
            @Valid @RequestBody CreateCommentRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                         ) {
        return commentService.createComment(storyId, request, userDetails.getId());
    }

    @PatchMapping("/{commentId}")
    public CommentResponse updateComment (
            @PathVariable UUID commentId,
            @Valid @RequestBody UpdateCommentRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                         ) {
        return commentService.updateComment(
                commentId,
                userDetails.getId(),
                request
                                           );
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment (
            @PathVariable UUID commentId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                              ) {
        commentService.deleteComment(
                commentId,
                userDetails.getId()
                                    );
    }

    @GetMapping("/story/{storyId}")
    public Page<CommentResponse> getStoryComments (
            @PathVariable UUID storyId,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
                                                  ) {
        return commentService.getStoryComments(storyId, pageable);
    }

    @GetMapping("/{commentId}/replies")
    public Page<CommentResponse> getReplies (
            @PathVariable UUID commentId,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
                                            ) {
        return commentService.getReplies(commentId, pageable);
    }
}
