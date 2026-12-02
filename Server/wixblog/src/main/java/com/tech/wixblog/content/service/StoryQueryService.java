package com.tech.wixblog.content.service;

import com.tech.wixblog.common.exception.ContentNotFoundException;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.domain.StorySearchSort;
import com.tech.wixblog.content.domain.StoryStatus;
import com.tech.wixblog.content.domain.Tag;
import com.tech.wixblog.content.dto.StoryResponse;
import com.tech.wixblog.content.dto.StorySearchRequest;
import com.tech.wixblog.content.dto.StorySearchResponse;
import com.tech.wixblog.content.dto.StoryReviewResponse;
import com.tech.wixblog.content.mapper.StoryMapper;
import com.tech.wixblog.content.mapper.StoryReviewMapper;
import com.tech.wixblog.content.repository.StoryEditDraftRepository;
import com.tech.wixblog.content.repository.StoryRepository;
import com.tech.wixblog.content.repository.StoryReviewRepository;
import com.tech.wixblog.content.repository.StorySearchSpecification;
import com.tech.wixblog.identity.user.domain.UserStatus;
import com.tech.wixblog.identity.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Reads stories.
 * <p>
 * The public methods hide the stories of suspended and deactivated accounts. That
 * is a visibility rule, not a deletion rule: the rows stay, so an administrator can
 * restore the account and the content comes back with it.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoryQueryService {
    private final StoryRepository storyRepository;
    private final StoryEditDraftRepository editDraftRepository;
    private final StoryReviewRepository storyReviewRepository;
    private final StoryMapper storyMapper;
    private final StoryReviewMapper storyReviewMapper;
    private final UserRepository userRepository;

    /* ------------------------------------------------------------------ */
    /* Public                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * A published story by slug.
     * <p>
     * Restricted to active authors, so a suspended account's story reads as absent
     * rather than as forbidden: a stranger should not be able to learn that an id or
     * a slug once belonged to somebody.
     */
    public StoryResponse getPublicStoryBySlug (String slug) {
        Story story = storyRepository.findBySlugAndStatusAndAuthorStatus(
                              slug, StoryStatus.PUBLISHED, UserStatus.ACTIVE)
                                      .orElseThrow(() -> new ContentNotFoundException(
                                              "Story not found."));
        return storyMapper.toResponse(story);
    }

    public Page<StoryResponse> getPublishedStories (Pageable pageable) {
        return storyRepository.findAllByStatusAndAuthorStatus(
                        StoryStatus.PUBLISHED, UserStatus.ACTIVE, pageable)
                .map(storyMapper::toResponse);
    }

    public Page<StoryResponse> getPublishedByCategory (String categorySlug, Pageable pageable) {
        return storyRepository.findAllByCategorySlugAndStatusAndAuthorStatus(
                        categorySlug, StoryStatus.PUBLISHED, UserStatus.ACTIVE, pageable)
                .map(storyMapper::toResponse);
    }

    public Page<StoryResponse> getPublishedByTag (String tagSlug, Pageable pageable) {
        return storyRepository.findAllByTagSlugAndStatusAndAuthorStatus(
                        tagSlug, StoryStatus.PUBLISHED, UserStatus.ACTIVE, pageable)
                .map(storyMapper::toResponse);
    }

    /**
     * Searches published stories.
     * <p>
     * The specification already restricts the result to published stories by an
     * active author, so this method only has to translate the caller's sort choice
     * into a page request.
     */
    public Page<StorySearchResponse> search (StorySearchRequest request) {
        Specification<Story> specification = StorySearchSpecification.all(
                StorySearchSpecification.publishedAndVisible(),
                StorySearchSpecification.text(request.q()),
                StorySearchSpecification.category(request.categoryId()),
                StorySearchSpecification.tag(request.tag())
        );
        Pageable pageable = PageRequest.of(
                request.pageIndex(),
                request.pageSize(),
                sortFor(request.sortOrder())
        );
        return storyRepository.findAll(specification, pageable)
                              .map(this::toSearchResponse);
    }

    private Sort sortFor (StorySearchSort sort) {
        return switch (sort) {
            case OLDEST -> Sort.by(Sort.Direction.ASC, "publishedAt");
            case LATEST -> Sort.by(Sort.Direction.DESC, "publishedAt");
        };
    }

    /**
     * Maps a story to its search row.
     * <p>
     * Hand-written rather than generated: the search row has to reach into the
     * author and category, and doing that with MapStruct would make the lazy
     * associations explicit in the mapping when they are already handled by the
     * entity graph on the query.
     */
    private StorySearchResponse toSearchResponse (Story story) {
        return new StorySearchResponse(
                story.getId(),
                story.getTitle(),
                story.getSubtitle(),
                story.getExcerpt(),
                story.getSlug(),
                story.getCoverMediaAssetId(),
                story.getAuthor() == null ? null : story.getAuthor().getId(),
                story.getAuthor() == null ? null : story.getAuthor().getUsername(),
                story.getCategory() == null ? null : story.getCategory().getId(),
                story.getCategory() == null ? null : story.getCategory().getName(),
                story.getTags() == null
                        ? List.of()
                        : story.getTags().stream().map(Tag::getId).toList(),
                story.getStatus(),
                story.getReadingTimeMinutes(),
                story.getPublishedAt()
        );
    }

    /* ------------------------------------------------------------------ */
    /* Owner and admin                                                    */
    /* ------------------------------------------------------------------ */

    public StoryResponse getMyStory (UUID id, Long authorId) {
        Story story = storyRepository.findByIdAndAuthor_Id(id, authorId)
                .orElseThrow(() -> new ContentNotFoundException("Story not found."));
        return storyMapper.toResponse(story);
    }

    public Page<StoryResponse> getMyStories (StoryStatus status, Pageable pageable, Long authorId) {
        requireUser(authorId);
        Page<Story> page = status == null
                ? storyRepository.findAllByAuthor_Id(authorId, pageable)
                : storyRepository.findAllByAuthor_IdAndStatus(authorId, status, pageable);
        return page.map(storyMapper::toResponse);
    }

    /**
     * Any story, whatever its status, for an administrator.
     */
    public StoryResponse getStoryForAdmin (UUID id) {
        Story story = storyRepository.findById(id)
                .orElseThrow(() -> new ContentNotFoundException("Story not found."));
        return storyMapper.toResponse(story);
    }

    /**
     * Any story, whatever its status, for an administrator.
     */
    public Page<StoryResponse> getStoriesForAdmin (StoryStatus storyStatus, Pageable pageable) {
        return  storyRepository.findAllByStatus(StoryStatus.IN_REVIEW,
                                                pageable).map(storyMapper::toResponse);
    }

    /**
     * The editorial history of a story, most recent first.
     * <p>
     * Visible to the story's author: knowing that a submission was rejected and why
     * is the whole point of the review trail.
     */
    public List<StoryReviewResponse> getReviewHistory (UUID storyId) {
        requireStory(storyId);
        return storyReviewRepository
                .findAllByStoryIdOrderByReviewedAtDesc(storyId)
                .stream()
                .map(storyReviewMapper::toResponse)
                .toList();
    }

    /**
     * The reviews an administrator has written.
     */
    public List<StoryReviewResponse> getReviewsByReviewer (Long reviewerId) {
        requireUser(reviewerId);
        return storyReviewRepository
                .findAllByReviewerIdOrderByReviewedAtDesc(reviewerId)
                .stream()
                .map(storyReviewMapper::toResponse)
                .toList();
    }

    private void requireUser (Long authorId) {
        userRepository.findById(authorId)
                      .orElseThrow(() -> new UsernameNotFoundException(
                              "User not found with id " + authorId));
    }

    private Story requireStory (UUID storyId) {
        return storyRepository.findById(storyId)
                .orElseThrow(() -> new ContentNotFoundException("Story not found."));
    }
}