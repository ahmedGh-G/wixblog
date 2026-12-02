package com.tech.wixblog.content.controller;

import com.tech.wixblog.content.domain.StoryStatus;
import com.tech.wixblog.content.dto.StoryResponse;
import com.tech.wixblog.content.dto.StoryEditDraftResponse;
import com.tech.wixblog.content.dto.StoryReviewRequest;
import com.tech.wixblog.content.service.StoryCommandService;
import com.tech.wixblog.content.service.StoryQueryService;
import com.tech.wixblog.identity.security.UserDetailsImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Editorial operations on stories.
 * <p>
 * These live under {@code /admin/**}, which the security configuration already
 * restricts to the {@code ADMIN} role.
 */
@Tag(
        name = "Administration (Stories)",
        description = "Reviewing and managing stories."
)
@RestController
@RequestMapping("/admin/story")
@RequiredArgsConstructor
public class AdminStoryController {
    private final StoryCommandService commandService;
    private final StoryQueryService queryService;

    @Operation(summary = "Preview a story in any state")
    @GetMapping("/{storyId}")
    public StoryResponse preview (@PathVariable UUID storyId) {
        return queryService.getStoryForAdmin(storyId);
    }

    @Operation(summary = "Preview a stories states")
    @GetMapping
    public Page<StoryResponse> getAllStoriesStates (@ParameterObject@PageableDefault(size = 20,
                                                                                    sort =
            "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {
        return queryService.getStoriesForAdmin(StoryStatus.IN_REVIEW, pageable);
    }

    @Operation(summary = "Approve a story submission")
    @PostMapping("/{storyId}/approve")
    public StoryResponse approve (@PathVariable UUID storyId,
                                  @Valid @RequestBody StoryReviewRequest request,
                                  @AuthenticationPrincipal UserDetailsImpl principal) {
        return commandService.approveStory(storyId, request.publishAt(),
                                           request.feedback(), principal.getId());
    }

    @Operation(summary = "Reject a story submission")
    @PostMapping("/{storyId}/reject")
    public StoryResponse reject (@PathVariable UUID storyId,
                                 @Valid @RequestBody StoryReviewRequest request,
                                 @AuthenticationPrincipal UserDetailsImpl principal) {
        return commandService.rejectStory(storyId, request.feedback(),
                                          principal.getId());
    }

    @Operation(summary = "Approve an edit working copy")
    @PostMapping("/{storyId}/edit-draft/approve")
    public StoryResponse approveEdit (@PathVariable UUID storyId,
                                      @Valid @RequestBody StoryReviewRequest request,
                                      @AuthenticationPrincipal UserDetailsImpl principal) {
        return commandService.approveEdit(storyId, request.feedback(),
                                          principal.getId());
    }

    @Operation(summary = "Reject an edit working copy")
    @PostMapping("/{storyId}/edit-draft/reject")
    public StoryEditDraftResponse rejectEdit (@PathVariable UUID storyId,
                                              @Valid @RequestBody StoryReviewRequest request,
                                              @AuthenticationPrincipal UserDetailsImpl principal) {
        return commandService.rejectEdit(storyId, request.feedback(),
                                         principal.getId());
    }

    @Operation(
            summary = "Permanently delete a story",
            description = "Only published or archived stories can be hard-deleted."
    )
    @DeleteMapping("/{storyId}")
    @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void hardDelete (@PathVariable UUID storyId) {
        commandService.adminHardDeletePublishedStory(storyId);
    }
}