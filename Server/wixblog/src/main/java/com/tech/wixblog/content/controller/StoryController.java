package com.tech.wixblog.content.controller;

import com.tech.wixblog.content.domain.StoryStatus;
import com.tech.wixblog.content.dto.*;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(
        name = "Stories",
        description = "Authoring, reading and searching stories."
)
@RestController
@RequestMapping("/story")
@RequiredArgsConstructor
public class StoryController {
    private final StoryCommandService commandService;
    private final StoryQueryService queryService;

    /* ------------------------------------------------------------------ */
    /* Public reading                                                     */
    /* ------------------------------------------------------------------ */

    @Operation(
            summary = "Search and filter published stories",
            description = """
                    Every criterion is optional. Only published stories by an active
                    author are returned. The free-text match covers the title, the
                    subtitle and the excerpt, not the body.
                    """
    )
    @GetMapping("/search")
    public Page<StorySearchResponse> search (@ParameterObject StorySearchRequest request) {
        return queryService.search(request);
    }

    @Operation(summary = "List published stories")
    @GetMapping
    public Page<StoryResponse> published (
            @ParameterObject @PageableDefault(size = 20, sort = "publishedAt",
                                              direction = Sort.Direction.DESC)
            Pageable pageable) {
        return queryService.getPublishedStories(pageable);
    }

    @Operation(summary = "Read a published story by slug")
    @GetMapping("/slug/{slug}")
    public StoryResponse publicStory (@PathVariable String slug) {
        return queryService.getPublicStoryBySlug(slug);
    }

    @Operation(summary = "List published stories in a category")
    @GetMapping("/category/{slug}")
    public Page<StoryResponse> byCategory (
            @PathVariable String slug,
            @ParameterObject @PageableDefault(size = 20, sort = "publishedAt",
                                              direction = Sort.Direction.DESC)
            Pageable pageable) {
        return queryService.getPublishedByCategory(slug, pageable);
    }

    @Operation(summary = "List published stories carrying a tag")
    @GetMapping("/tag/{slug}")
    public Page<StoryResponse> byTag (
            @PathVariable String slug,
            @ParameterObject @PageableDefault(size = 20, sort = "publishedAt",
                                              direction = Sort.Direction.DESC)
            Pageable pageable) {
        return queryService.getPublishedByTag(slug, pageable);
    }

    /* ------------------------------------------------------------------ */
    /* The caller's own stories                                           */
    /* ------------------------------------------------------------------ */

    @Operation(summary = "List the caller's own stories")
    @GetMapping("/me")
    public Page<StoryResponse> mine (
            @RequestParam(required = false) StoryStatus status,
            @AuthenticationPrincipal UserDetailsImpl principal,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt",
                                              direction = Sort.Direction.DESC)
            Pageable pageable) {
        return queryService.getMyStories(status, pageable, requirePrincipal(principal).getId());
    }

    @Operation(summary = "Read one of the caller's own stories")
    @GetMapping("/me/{storyId}")
    public StoryResponse myStory (@PathVariable UUID storyId,
                                  @AuthenticationPrincipal UserDetailsImpl principal) {
        return queryService.getMyStory(storyId, requirePrincipal(principal).getId());
    }

    @Operation(summary = "Start a draft")
    @PostMapping
    public ResponseEntity<StoryResponse> create (
            @Valid @RequestBody StoryCreateRequest request,
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(commandService.createDraft(
                                     request, requirePrincipal(principal).getId()));
    }

    @Operation(
            summary = "Edit a draft",
            description = """
                    Only a draft or a rejected story can be edited. Editing a
                    rejected story returns it to draft.
                    """
    )
    @PatchMapping("/{storyId}")
    public StoryResponse update (@PathVariable UUID storyId,
                                 @AuthenticationPrincipal UserDetailsImpl principal,
                                 @Valid @RequestBody StoryUpdateRequest request) {
        return commandService.updateDraft(storyId, request,
                                          requirePrincipal(principal).getId());
    }

    @Operation(summary = "Delete a draft")
    @DeleteMapping("/{storyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete (@PathVariable UUID storyId,
                        @AuthenticationPrincipal UserDetailsImpl principal) {
        commandService.deleteDraft(storyId, requirePrincipal(principal).getId());
    }

    @Operation(summary = "Submit a draft for review")
    @PostMapping("/{storyId}/submit")
    public StoryResponse submit (@PathVariable UUID storyId,
                                 @AuthenticationPrincipal UserDetailsImpl principal) {
        return commandService.submitForReview(storyId,
                                              requirePrincipal(principal).getId());
    }

    @Operation(summary = "Archive a published story")
    @PostMapping("/{storyId}/archive")
    public StoryResponse archive (@PathVariable UUID storyId,
                                  @AuthenticationPrincipal UserDetailsImpl principal) {
        return commandService.archiveStory(storyId, requirePrincipal(principal).getId());
    }

    @Operation(
            summary = "Reschedule a scheduled story",
            description = "The new publication time must be in the future."
    )
    @PutMapping("/{storyId}/schedule")
    public StoryResponse reschedule (@PathVariable UUID storyId,
                                     @AuthenticationPrincipal UserDetailsImpl principal,
                                     @Valid @RequestBody ScheduleStoryRequest request) {
        return commandService.rescheduleStory(storyId, request.publishAt(),
                                              requirePrincipal(principal).getId());
    }

    @Operation(
            summary = "Cancel a scheduled publication",
            description = "Returns the story to draft."
    )
    @DeleteMapping("/{storyId}/schedule")
    public StoryResponse cancelSchedule (@PathVariable UUID storyId,
                                         @AuthenticationPrincipal UserDetailsImpl principal) {
        return commandService.cancelScheduledPublication(
                storyId, requirePrincipal(principal).getId());
    }

    @Operation(summary = "The editorial history of a story")
    @GetMapping("/{storyId}/reviews")
    public List<StoryReviewResponse> reviewHistory (@PathVariable UUID storyId) {
        return queryService.getReviewHistory(storyId);
    }

    /* ------------------------------------------------------------------ */
    /* Edit working copies                                                */
    /* ------------------------------------------------------------------ */

    @Operation(
            summary = "Start an edit working copy",
            description = """
                    Only a published story can have one, and only one at a time. The
                    working copy is a snapshot: the published story stays live while
                    the edit is being prepared.
                    """
    )
    @PostMapping("/{storyId}/edit-draft")
    public ResponseEntity<StoryEditDraftResponse> createEditDraft (
            @PathVariable UUID storyId,
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(commandService.createEditDraft(
                                     storyId, requirePrincipal(principal).getId()));
    }

    @Operation(summary = "Edit a working copy")
    @PatchMapping("/{storyId}/edit-draft")
    public StoryEditDraftResponse updateEditDraft (
            @PathVariable UUID storyId,
            @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody StoryUpdateRequest request) {
        return commandService.updateEditDraft(storyId, request,
                                              requirePrincipal(principal).getId());
    }

    @Operation(summary = "Submit a working copy for review")
    @PostMapping("/{storyId}/edit-draft/submit")
    public StoryEditDraftResponse submitEdit (@PathVariable UUID storyId,
                                              @AuthenticationPrincipal UserDetailsImpl principal) {
        return commandService.submitEditDraft(storyId,
                                              requirePrincipal(principal).getId());
    }

    @Operation(summary = "Discard a working copy that is not under review")
    @DeleteMapping("/{storyId}/edit-draft")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void discardEdit (@PathVariable UUID storyId,
                             @AuthenticationPrincipal UserDetailsImpl principal) {
        commandService.discardEditDraft(storyId, requirePrincipal(principal).getId());
    }

    /**
     * The caller of an endpoint that only a signed-in user may reach.
     * <p>
     * Refusing a missing principal explicitly turns what would otherwise be a
     * {@code NullPointerException} reported as a server error into the 401 it
     * actually is.
     */
    private UserDetailsImpl requirePrincipal (UserDetailsImpl principal) {
        if (principal == null) {
            throw new InsufficientAuthenticationException(
                    "Authentication is required to access this resource."
            );
        }
        return principal;
    }
}