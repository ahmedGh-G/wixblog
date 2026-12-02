package com.tech.wixblog.content.domain;

import com.tech.wixblog.common.Audit;
import com.tech.wixblog.identity.user.domain.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * A decision taken on a story or on an edit working copy.
 * <p>
 * Reviews are an audit trail, so they are written once and never updated. That is
 * why the story is referenced by value rather than by association: a story may be
 * hard-deleted by an administrator, and the record of why it was approved should
 * survive that.
 * <p>
 * The reviewer is a real association, because the diagram shows one, but it is
 * nullable with {@code ON DELETE SET NULL} so that removing a reviewer's account
 * does not destroy the history. The username is snapshotted alongside it for the
 * same reason: once the account is gone the association is null, and the snapshot
 * is the only thing that still says who decided.
 */
@Entity
@Table(
        name = "story_reviews",
        indexes = {
                @Index(name = "idx_story_reviews_story", columnList = "story_id"),
                @Index(name = "idx_story_reviews_reviewer", columnList = "reviewer_id"),
                @Index(name = "idx_story_reviews_reviewed_at", columnList = "reviewed_at")
        }
)
@Getter
@NoArgsConstructor
public class StoryReview extends Audit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The story the decision concerns.
     * <p>
     * Deliberately scalar: a hard-deleted story must not take its review history
     * with it.
     */
    @Column(name = "story_id", nullable = false)
    private UUID storyId;

    /**
     * The edit working copy, when the decision concerns an edit rather than an
     * initial publication.
     */
    @Column(name = "edit_draft_id")
    private UUID editDraftId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 30)
    private ReviewTargetType targetType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewDecision decision;

    @Size(max = 1000)
    @Column(length = 1000)
    private String feedback;

    /**
     * Who took the decision. Nullable, and cleared rather than cascaded when the
     * reviewer's account is removed.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "reviewer_id",
            foreignKey = @ForeignKey(
                    name = "fk_story_reviews_reviewer",
                    foreignKeyDefinition =
                            "FOREIGN KEY (reviewer_id) REFERENCES users (id) ON DELETE SET NULL"
            )
    )
    private User reviewer;

    /**
     * The reviewer's username at the time of the decision.
     * <p>
     * A snapshot, not a lookup: it stays readable after the account is deleted and
     * it stays truthful if the account is later renamed.
     */
    @Size(max = 20)
    @Column(name = "reviewer_username", length = 20)
    private String reviewerUsername;

    @Column(name = "reviewed_at", nullable = false)
    private Instant reviewedAt;

    public StoryReview (
            UUID storyId,
            UUID editDraftId,
            ReviewTargetType targetType,
            ReviewDecision decision,
            String feedback,
            User reviewer,
            Instant reviewedAt
                    ) {
        this.storyId = storyId;
        this.editDraftId = editDraftId;
        this.targetType = targetType;
        this.decision = decision;
        this.feedback = feedback;
        this.reviewer = reviewer;
        this.reviewerUsername = reviewer == null ? null : reviewer.getUsername();
        this.reviewedAt = reviewedAt == null ? Instant.now() : reviewedAt;
    }

    /**
     * The username to display for this review.
     * <p>
     * The snapshot wins while it exists; the live association is the fallback for
     * rows written before the snapshot column was introduced.
     */
    public String displayReviewerUsername () {
        if (reviewerUsername != null) {
            return reviewerUsername;
        }
        return reviewer == null ? null : reviewer.getUsername();
    }
}