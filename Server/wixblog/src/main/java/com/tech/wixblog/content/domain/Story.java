package com.tech.wixblog.content.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.tech.wixblog.common.VersionedAudit;
import com.tech.wixblog.common.exception.InvalidContentStateException;
import com.tech.wixblog.identity.user.domain.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A story.
 * <p>
 * The lifecycle lives on the entity rather than in the service so that every path
 * through it is subject to the same rules. The transitions are:
 * <pre>
 *   DRAFT ──submit──▶ IN_REVIEW ──approve (now)────▶ PUBLISHED
 *                       │   │  └─approve (future)──▶ SCHEDULED ──due──▶ PUBLISHED
 *                       │   └──reject────────────────▶ REJECTED ──edit──▶ DRAFT
 *                       └──reject────────────────────▶ REJECTED ──submit──▶ IN_REVIEW
 *   SCHEDULED ──cancel──▶ DRAFT
 *   PUBLISHED ──archive─▶ ARCHIVED
 * </pre>
 * An illegal transition is refused rather than silently ignored, so a stale client
 * learns that its view of the story is out of date.
 */
@Entity
@Table(
        name = "stories",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_stories_slug",
                        columnNames = "slug"
                )
        },
        indexes = {
                @Index(name = "idx_stories_author", columnList = "author_id"),
                @Index(name = "idx_stories_status", columnList = "status"),
                @Index(name = "idx_stories_scheduled_at", columnList = "scheduled_at"),
                @Index(name = "idx_stories_category", columnList = "category_id"),
                @Index(name = "idx_stories_published_at", columnList = "published_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Story extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String title;

    @Size(max = 200)
    @Column(length = 200)
    private String subtitle;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String slug;

    @Size(max = 500)
    @Column(length = 500)
    private String excerpt;

    /**
     * Complete Editor.js output document.
     * <p>
     * Example:
     * { "time": 1794400000000, "blocks": [...], "version": "2.x" }
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content", nullable = false, columnDefinition = "jsonb")
    private JsonNode content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StoryStatus status = StoryStatus.DRAFT;

    /**
     * When a scheduled story is due to be published. Only meaningful while the
     * status is {@link StoryStatus#SCHEDULED}.
     */
    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    /**
     * When the story first went live. Only meaningful once the status has reached
     * {@link StoryStatus#PUBLISHED} at least once.
     */
    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    @Column(nullable = false)
    private Boolean featured = false;

    @Column(name = "reading_time_minutes")
    private Integer readingTimeMinutes;

    @Column(name = "allow_comments", nullable = false)
    private boolean allowComments = true;

    /**
     * The cover image.
     * <p>
     * A scalar reference rather than an association: the media module may retire
     * the asset without a foreign key vetoing it, and the story simply renders
     * without a cover. The diagram shows this as an attribute, not an association.
     */
    @Column(name = "cover_media_asset_id")
    private UUID coverMediaAssetId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /**
     * The story's tags, capped at five by {@link #setTags(Set)}.
     * <p>
     * {@link BatchSize} is what keeps the tag list from becoming an N+1: a page of
     * stories would otherwise issue one query per story for its tags. The batch
     * size loads the tags for the whole page in one statement.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "story_tags",
            joinColumns = @JoinColumn(name = "story_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"),
            uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uk_story_tags_story_tag",
                            columnNames = {"story_id", "tag_id"}
                    )
            },
            indexes = {
                    @Index(name = "idx_story_tags_tag", columnList = "tag_id")
            }
    )
    @BatchSize(size = 50)
    private Set<Tag> tags = new HashSet<>();

    @OneToOne(
            mappedBy = "story",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private StoryEditDraft editDraft;

    public Story (
            String title,
            String slug,
            JsonNode content,
            UUID coverMediaAssetId,
            User author,
            Category category
             ) {
        this.title = title;
        this.slug = slug;
        this.content = content;
        this.coverMediaAssetId = coverMediaAssetId;
        this.author = author;
        this.category = category;
    }

    /* ------------------------------------------------------------------ */
    /* State machine                                                       */
    /* ------------------------------------------------------------------ */

    /**
     * Sends the story for editorial review.
     *
     * @throws InvalidContentStateException when the story is not in a state that
     *                                      can be submitted
     */
    public void submitForReview () {
        if (status != StoryStatus.DRAFT && status != StoryStatus.REJECTED) {
            throw new InvalidContentStateException(
                    "Only a draft or a rejected story can be submitted for review, "
                            + "but this story is " + status + "."
            );
        }
        this.status = StoryStatus.IN_REVIEW;
    }

    /**
     * Approves the story, either immediately or at a future time.
     * <p>
     * A {@code publishAt} in the future moves the story to
     * {@link StoryStatus#SCHEDULED}; a null or past value publishes it now. This is
     * the only way a story leaves review for a live state.
     *
     * @param publishAt when to publish, or {@code null} to publish immediately
     */
    public void approve (Instant publishAt) {
        if (status != StoryStatus.IN_REVIEW) {
            throw new InvalidContentStateException(
                    "Only a story under review can be approved, but this story is "
                            + status + "."
            );
        }
        if (publishAt != null && publishAt.isAfter(Instant.now())) {
            this.status = StoryStatus.SCHEDULED;
            this.scheduledAt = publishAt;
            this.publishedAt = null;
            return;
        }
        publishNow();
    }

    /**
     * Publishes the story immediately.
     *
     * @throws InvalidContentStateException when the story is not under review
     */
    public void publishNow () {
        if (status != StoryStatus.IN_REVIEW && status != StoryStatus.SCHEDULED) {
            throw new InvalidContentStateException(
                    "Only a story under review or scheduled for publication can be "
                            + "published, but this story is " + status + "."
            );
        }
        this.status = StoryStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.scheduledAt = null;
    }

    /**
     * Rejects the story.
     *
     * @throws InvalidContentStateException when the story is not under review
     */
    public void reject () {
        if (status != StoryStatus.IN_REVIEW) {
            throw new InvalidContentStateException(
                    "Only a story under review can be rejected, but this story is "
                            + status + "."
            );
        }
        this.status = StoryStatus.REJECTED;
    }

    /**
     * Returns a rejected story to draft so that its author can revise it.
     * <p>
     * This is what {@code updateDraft} calls, so that editing a rejected story is
     * expressed as a transition rather than as an assignment.
     */
    public void returnToDraft () {
        if (status != StoryStatus.REJECTED && status != StoryStatus.DRAFT) {
            throw new InvalidContentStateException(
                    "Only a rejected or draft story can be revised, but this story is "
                            + status + "."
            );
        }
        this.status = StoryStatus.DRAFT;
    }

    /**
     * Cancels a scheduled publication and returns the story to draft.
     *
     * @throws InvalidContentStateException when the story is not scheduled
     */
    public void cancelSchedule () {
        if (status != StoryStatus.SCHEDULED) {
            throw new InvalidContentStateException(
                    "Only a scheduled story can have its publication cancelled, but "
                            + "this story is " + status + "."
            );
        }
        this.status = StoryStatus.DRAFT;
        this.scheduledAt = null;
        this.publishedAt = null;
    }

    /**
     * Reschedules a story that is already scheduled.
     *
     * @throws InvalidContentStateException when the story is not scheduled
     */
    public void reschedule (Instant publishAt) {
        if (status != StoryStatus.SCHEDULED) {
            throw new InvalidContentStateException(
                    "Only a scheduled story can be rescheduled, but this story is "
                            + status + "."
            );
        }
        if (publishAt == null || !publishAt.isAfter(Instant.now())) {
            throw new InvalidContentStateException(
                    "A new publication time must be in the future."
            );
        }
        this.scheduledAt = publishAt;
    }

    /**
     * Archives a published story.
     *
     * @throws InvalidContentStateException when the story is not published
     */
    public void archive () {
        if (status != StoryStatus.PUBLISHED) {
            throw new InvalidContentStateException(
                    "Only a published story can be archived, but this story is "
                            + status + "."
            );
        }
        this.status = StoryStatus.ARCHIVED;
        this.archivedAt = Instant.now();
        this.publishedAt = null;
        this.scheduledAt = null;
    }

    /* ------------------------------------------------------------------ */
    /* Queries                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * Whether the story may be read by someone who is not its author or an
     * administrator. A scheduled story is included because its own author needs to
     * be able to preview it, and because the public listing hides it by status.
     */
    public boolean isPublished () {
        return status == StoryStatus.PUBLISHED;
    }

    public boolean isOwnedBy (Long userId) {
        return author != null && userId != null && userId.equals(author.getId());
    }

    /* ------------------------------------------------------------------ */
    /* Tag handling                                                        */
    /* ------------------------------------------------------------------ */

    public void addTag (Tag tag) {
        if (tag == null) {
            throw new IllegalArgumentException("Tag cannot be null");
        }
        if (tags.size() >= 5 && !tags.contains(tag)) {
            throw new IllegalStateException("A story cannot have more than 5 tags");
        }
        tags.add(tag);
    }

    public void removeTag (Tag tag) {
        if (tag != null) {
            tags.remove(tag);
        }
    }

    public void setTags (Set<Tag> newTags) {
        if (newTags == null) {
            this.tags.clear();
            return;
        }
        if (newTags.size() > 5) {
            throw new IllegalArgumentException("A story cannot have more than 5 tags");
        }
        this.tags.clear();
        this.tags.addAll(newTags);
    }

    public void setEditDraft (StoryEditDraft editDraft) {
        this.editDraft = editDraft;
        if (editDraft != null) {
            editDraft.setStory(this);
        }
    }

    /**
     * Detaches the edit working copy.
     * <p>
     * The inverse side is cleared explicitly: with {@code orphanRemoval} the
     * working copy is deleted when the association is broken, and breaking it from
     * the owning side alone would leave the child pointing at a story that no
     * longer claims it.
     */
    public void clearEditDraft () {
        if (this.editDraft != null) {
            this.editDraft.setStory(null);
        }
        this.editDraft = null;
    }
}