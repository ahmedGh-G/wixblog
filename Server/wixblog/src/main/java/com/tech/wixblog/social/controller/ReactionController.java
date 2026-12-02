package com.tech.wixblog.social.controller;

import com.tech.wixblog.identity.security.UserDetailsImpl;
import com.tech.wixblog.social.dto.ReactionRequest;
import com.tech.wixblog.social.dto.ReactionResponse;
import com.tech.wixblog.social.service.ReactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/reaction")
@RequiredArgsConstructor
public class ReactionController {
    private final ReactionService reactionService;

    @PutMapping("/story/{storyId}")
    public ReactionResponse reactToStory (
            @PathVariable UUID storyId,
            @Valid @RequestBody ReactionRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                         ) {
        return reactionService.reactToStory(
                storyId,
                userDetails.getId(),
                request
                                           );
    }

    @DeleteMapping("/story/{storyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeStoryReaction (
            @PathVariable UUID storyId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                    ) {
        reactionService.removeStoryReaction(
                storyId,
                userDetails.getId()
                                           );
    }

    @PutMapping("/comment/{commentId}")
    public ReactionResponse reactToComment (
            @PathVariable UUID commentId,
            @Valid @RequestBody ReactionRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                           ) {
        return reactionService.reactToComment(
                commentId,
                userDetails.getId(),
                request
                                             );
    }

    @DeleteMapping("/comment/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCommentReaction (
            @PathVariable UUID commentId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                      ) {
        reactionService.removeCommentReaction(
                commentId,
                userDetails.getId()
                                             );
    }
}
