package com.tech.wixblog.content.service;

import com.tech.wixblog.common.exception.ContentConflictException;
import com.tech.wixblog.common.exception.ContentNotFoundException;
import com.tech.wixblog.content.domain.*;
import com.tech.wixblog.content.dto.*;
import com.tech.wixblog.content.mapper.StoryEditDraftMapper;
import com.tech.wixblog.content.mapper.StoryMapper;
import com.tech.wixblog.content.repository.CategoryRepository;
import com.tech.wixblog.content.repository.StoryEditDraftRepository;
import com.tech.wixblog.content.repository.StoryRepository;
import com.tech.wixblog.content.repository.StoryReviewRepository;
import com.tech.wixblog.content.repository.TagRepository;
import com.tech.wixblog.content.validation.StoryPublicationValidator;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.repository.UserRepository;
import com.tech.wixblog.media.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Every write to a story, an edit working copy or a review decision.
 * <p>
 * The status transitions themselves live on the entities. What this class adds is
 * the checking around them: that the caller owns the story, that the referenced
 * category, tags and cover are usable, and that a rejected transition is reported
 * as a conflict rather than as a server error.
 * <p>
 * The admin-facing review methods are here rather than in a separate service
 * because approving an edit and approving a publication share the same decision
 * record and the same slug rules.
 */
@Service
@RequiredArgsConstructor
public class StoryCommandService {
    private final StoryRepository storyRepository;
    private final StoryEditDraftRepository editDraftRepository;
    private final StoryReviewRepository storyReviewRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final StoryMapper storyMapper;
    private final StoryEditDraftMapper editDraftMapper;
    private final StoryPublicationValidator publicationValidator;
    private final MediaService mediaService;

    /* ------------------------------------------------------------------ */
    /* Drafts                                                             */
    /* ------------------------------------------------------------------ */

    @Transactional
    public StoryResponse createDraft (StoryCreateRequest request, Long authorId) {
        User author = requireUser(authorId);
        Category category = getActiveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds(), category);
        requireOwnedCover(request.coverMediaAssetId(), authorId);

        Story story = storyMapper.toEntity(request);
        story.setAuthor(author);
        story.setCategory(category);
        story.setTags(tags);
        story.setSlug(uniqueStorySlug(request.slug(), request.title(), null));
        story.setStatus(StoryStatus.DRAFT);
        return storyMapper.toResponse(storyRepository.save(story));
    }

    @Transactional
    public StoryResponse updateDraft (UUID storyId,
                                      StoryUpdateRequest request,
                                      Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        requireEditable(story);
        Category category = getActiveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds(), category);
        requireOwnedCover(request.coverMediaAssetId(), authorId);

        boolean allowComments = story.isAllowComments();
        storyMapper.updateEntity(request, story);
        story.setAllowComments(
                request.allowComments() == null ? allowComments : request.allowComments());
        story.setCategory(category);
        story.setTags(tags);
        story.setSlug(uniqueStorySlug(request.slug(), request.title(), storyId));
        /* Editing a rejected story returns it to draft. */
        story.returnToDraft();
        return storyMapper.toResponse(story);
    }

    @Transactional
    public void deleteDraft (UUID storyId, Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        requireEditable(story);
        storyRepository.delete(story);
    }

    @Transactional
    public StoryResponse submitForReview (UUID storyId, Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        requireEditable(story);
        publicationValidator.validate(story);
        story.submitForReview();
        return storyMapper.toResponse(story);
    }

    /* ------------------------------------------------------------------ */
    /* Edit working copies                                                */
    /* ------------------------------------------------------------------ */

    @Transactional
    public StoryEditDraftResponse createEditDraft (UUID storyId, Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        requirePublished(story);
        if (story.getEditDraft() != null) {
            throw new ContentConflictException(
                    "An edit working copy already exists for this story."
            );
        }
        StoryEditDraft draft = new StoryEditDraft();
        draft.setStory(story);
        draft.setStatus(EditStatus.EDITING);
        draft.setTitle(story.getTitle());
        draft.setSubtitle(story.getSubtitle());
        draft.setSlug(story.getSlug());
        draft.setExcerpt(story.getExcerpt());
        draft.setContent(story.getContent());
        draft.setCoverMediaAssetId(story.getCoverMediaAssetId());
        draft.setAllowComments(story.isAllowComments());
        draft.setCategory(story.getCategory());
        draft.setTags(new HashSet<>(story.getTags()));
        story.setEditDraft(draft);
        return editDraftMapper.toResponse(editDraftRepository.save(draft));
    }

    @Transactional
    public StoryEditDraftResponse updateEditDraft (UUID storyId,
                                                   StoryUpdateRequest request,
                                                   Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        requirePublished(story);
        StoryEditDraft draft = requireDraft(storyId);
        if (!draft.isEditable()) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "This edit working copy is under review and cannot be modified."
            );
        }
        Category category = getActiveCategory(request.categoryId());
        Set<Tag> tags = resolveTags(request.tagIds(), category);
        requireOwnedCover(request.coverMediaAssetId(), authorId);

        boolean allowComments = draft.isAllowComments();
        editDraftMapper.updateEntity(request, draft);
        draft.setAllowComments(
                request.allowComments() == null ? allowComments : request.allowComments());
        draft.setCategory(category);
        draft.setTags(tags);
        draft.setSlug(uniqueStorySlug(request.slug(), request.title(), storyId));
        return editDraftMapper.toResponse(draft);
    }

    @Transactional
    public StoryEditDraftResponse submitEditDraft (UUID storyId, Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        requirePublished(story);
        StoryEditDraft draft = requireDraft(storyId);
        publicationValidator.validateDraft(draft);
        draft.submitForReview();
        return editDraftMapper.toResponse(draft);
    }

    /**
     * Discards a working copy that is not under review.
     * <p>
     * A working copy under review is not the author's to discard: a reviewer may be
     * reading it.
     */
    @Transactional
    public void discardEditDraft (UUID storyId, Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        requirePublished(story);
        StoryEditDraft draft = requireDraft(storyId);
        if (draft.isUnderReview()) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "An edit under review cannot be discarded."
            );
        }
        story.clearEditDraft();
    }

    /* ------------------------------------------------------------------ */
    /* Editorial decisions                                                */
    /* ------------------------------------------------------------------ */

    /**
     * Approves a story that is under review, either immediately or at a future
     * time.
     *
     * @param publishAt when to publish, or {@code null} to publish immediately
     */
    @Transactional
    public StoryResponse approveStory (UUID storyId,
                                       Instant publishAt,
                                       String feedback,
                                       Long reviewerId) {
        Story story = requireStory(storyId);
        User reviewer = requireUser(reviewerId);
        story.approve(publishAt);
        recordReview(story, null, ReviewTargetType.INITIAL_PUBLICATION,
                     ReviewDecision.APPROVED, feedback, reviewer);
        return storyMapper.toResponse(story);
    }

    /**
     * Rejects a story that is under review.
     */
    @Transactional
    public StoryResponse rejectStory (UUID storyId, String feedback, Long reviewerId) {
        Story story = requireStory(storyId);
        User reviewer = requireUser(reviewerId);
        story.reject();
        recordReview(story, null, ReviewTargetType.INITIAL_PUBLICATION,
                     ReviewDecision.REJECTED, feedback, reviewer);
        return storyMapper.toResponse(story);
    }

    /**
     * Approves an edit working copy, applying it to the published story.
     * <p>
     * The working copy is the only place an edit exists, so approving it means
     * copying its fields onto the story and then discarding the copy. The slug is
     * re-checked against the stories table because the working copy's slug may
     * collide with a story created while it was under review.
     */
    @Transactional
    public StoryResponse approveEdit (UUID storyId, String feedback, Long reviewerId) {
        Story story = requireStory(storyId);
        User reviewer = requireUser(reviewerId);
        StoryEditDraft draft = requireDraft(storyId);
        if (!draft.isUnderReview()) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "Only an edit under review can be approved."
            );
        }
        if (storyRepository.existsBySlugAndIdNot(draft.getSlug(), storyId)) {
            throw new ContentConflictException(
                    "The edited slug is already used by another story. Change it and "
                            + "submit the edit again."
            );
        }
        story.setTitle(draft.getTitle());
        story.setSubtitle(draft.getSubtitle());
        story.setSlug(draft.getSlug());
        story.setExcerpt(draft.getExcerpt());
        story.setContent(draft.getContent());
        story.setCoverMediaAssetId(draft.getCoverMediaAssetId());
        story.setAllowComments(draft.isAllowComments());
        story.setCategory(draft.getCategory());
        story.setTags(new HashSet<>(draft.getTags()));
        story.clearEditDraft();
        recordReview(story, null, ReviewTargetType.EDIT, ReviewDecision.APPROVED,
                     feedback, reviewer);
        return storyMapper.toResponse(story);
    }

    /**
     * Rejects an edit working copy and returns it to its author for revision.
     */
    @Transactional
    public StoryEditDraftResponse rejectEdit (UUID storyId, String feedback, Long reviewerId) {
        Story story = requireStory(storyId);
        User reviewer = requireUser(reviewerId);
        StoryEditDraft draft = requireDraft(storyId);
        if (!draft.isUnderReview()) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "Only an edit under review can be rejected."
            );
        }
        draft.returnToEditing();
        recordReview(story, draft.getId(), ReviewTargetType.EDIT,
                     ReviewDecision.REJECTED, feedback, reviewer);
        return editDraftMapper.toResponse(draft);
    }

    /**
     * Records a decision.
     * <p>
     * Written through the repository rather than the entity manager so that the
     * snapshot of the reviewer's username is taken from the row that is about to be
     * persisted, not from an association that may be lazy.
     */
    private void recordReview (Story story,
                               UUID editDraftId,
                               ReviewTargetType targetType,
                               ReviewDecision decision,
                               String feedback,
                               User reviewer) {
        StoryReview review = new StoryReview(
                story.getId(),
                editDraftId,
                targetType,
                decision,
                feedback,
                reviewer,
                Instant.now()
        );
        storyReviewRepository.save(review);
    }

    /* ------------------------------------------------------------------ */
    /* Author lifecycle                                                   */
    /* ------------------------------------------------------------------ */

    @Transactional
    public StoryResponse archiveStory (UUID storyId, Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        requirePublished(story);
        if (story.getEditDraft() != null) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "Discard the existing edit working copy before archiving this story."
            );
        }
        story.archive();
        return storyMapper.toResponse(story);
    }

    @Transactional
    public StoryResponse rescheduleStory (UUID storyId, Instant publishAt, Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        story.reschedule(publishAt);
        return storyMapper.toResponse(story);
    }

    @Transactional
    public StoryResponse cancelScheduledPublication (UUID storyId, Long authorId) {
        Story story = getOwnedStory(storyId, authorId);
        story.cancelSchedule();
        return storyMapper.toResponse(story);
    }

    /**
     * Permanently removes a published or archived story.
     * <p>
     * Drafts and stories under review are not deletable this way: their author is
     * meant to use the draft delete, which keeps the audit trail honest about who
     * removed what.
     */
    @Transactional
    public void adminHardDeletePublishedStory (UUID storyId) {
        Story story = requireStory(storyId);
        if (!story.isPublished() && story.getStatus() != StoryStatus.ARCHIVED) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "Only published or archived stories can be removed through this "
                            + "operation, but this story is " + story.getStatus() + "."
            );
        }
        try {
            storyRepository.delete(story);
            storyRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ContentConflictException(
                    "The story is referenced by social interactions. Resolve those "
                            + "references before deleting it."
            );
        }
    }

    /* ------------------------------------------------------------------ */
    /* Scheduled publication                                              */
    /* ------------------------------------------------------------------ */

    /**
     * The ids of the stories whose scheduled publication time has arrived.
     * <p>
     * Read-only, and separate from {@link #publishOne(UUID)} so that the sweep can
     * give each story its own transaction. Doing both in one method would make the
     * per-story transaction a self-invocation, which Spring does not intercept, and
     * a single failure would roll back every story in the batch.
     *
     * @return the ids that are due, oldest first
     */
    @Transactional(readOnly = true)
    public List<UUID> findDueStoryIds () {
        return storyRepository.findDueForPublication(StoryStatus.SCHEDULED, Instant.now())
                              .stream()
                              .map(Story::getId)
                              .toList();
    }

    /**
     * Publishes one scheduled story.
     *
     * @return true when a story was published, false when it was already handled
     */
    @Transactional
    public boolean publishOne (UUID storyId) {
        Story story = requireStory(storyId);
        if (story.getStatus() != StoryStatus.SCHEDULED) {
            /* Another instance of the sweep got there first. */
            return false;
        }
        story.publishNow();
        storyRepository.save(story);
        return true;
    }

    /* ------------------------------------------------------------------ */
    /* Internals                                                          */
    /* ------------------------------------------------------------------ */

    private User requireUser (Long userId) {
        return userRepository.findById(userId)
                             .orElseThrow(() -> new UsernameNotFoundException(
                                     "User not found with id " + userId));
    }

    private Story requireStory (UUID storyId) {
        return storyRepository.findById(storyId)
                              .orElseThrow(() -> new ContentNotFoundException(
                                      "Story not found."));
    }

    private Story getOwnedStory (UUID id, Long userId) {
        requireUser(userId);
        return storyRepository.findByIdAndAuthor_Id(id, userId)
                              .orElseThrow(() -> new ContentNotFoundException(
                                      "Story not found."));
    }

    private StoryEditDraft requireDraft (UUID storyId) {
        return editDraftRepository.findByStoryId(storyId)
                                  .orElseThrow(() -> new ContentNotFoundException(
                                          "Edit working copy not found."));
    }

    private Category getActiveCategory (UUID id) {
        Category category = categoryRepository.findById(id)
                                            .orElseThrow(() -> new ContentNotFoundException(
                                                    "Category not found."));
        if (!category.isActive()) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "The selected category is inactive."
            );
        }
        return category;
    }

    private Set<Tag> resolveTags (Set<UUID> ids, Category category) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        if (ids.size() > 5) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "A story cannot have more than 5 tags."
            );
        }
        List<Tag> found = tagRepository.findAllByIdInAndActiveTrue(ids);
        if (found.size() != ids.size()) {
            throw new ContentNotFoundException(
                    "One or more selected tags do not exist or are inactive."
            );
        }
        for (Tag tag : found) {
            if (tag.getCategories().stream()
                   .noneMatch(c -> c.getId().equals(category.getId()))) {
                throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                        "Tag '" + tag.getName()
                                + "' is not compatible with the selected category."
                );
            }
        }
        return new HashSet<>(found);
    }

    /**
     * Confirms that the cover belongs to the caller.
     * <p>
     * Without this any authenticated user could point their story at somebody
     * else's asset by guessing its id.
     */
    private void requireOwnedCover (UUID assetId, Long authorId) {
        if (assetId == null) {
            return;
        }
        mediaService.requireOwnedAsset(assetId, authorId);
    }

    private String uniqueStorySlug (String requested, String title, UUID currentId) {
        String base = SlugUtils.slugify(
                requested == null || requested.isBlank() ? title : requested);
        if (base.isBlank()) {
            base = "story";
        }
        String candidate = base;
        int suffix = 2;
        while (currentId == null
                ? storyRepository.existsBySlug(candidate)
                : storyRepository.existsBySlugAndIdNot(candidate, currentId)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private void requireEditable (Story story) {
        if (story.getStatus() != StoryStatus.DRAFT
                && story.getStatus() != StoryStatus.REJECTED) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "This story cannot be edited while it is " + story.getStatus() + "."
            );
        }
    }

    private void requirePublished (Story story) {
        if (!story.isPublished()) {
            throw new com.tech.wixblog.common.exception.InvalidContentStateException(
                    "Only a published story can have an edit working copy, but this "
                            + "story is " + story.getStatus() + "."
            );
        }
    }
}