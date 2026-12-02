package com.tech.wixblog.content.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.tech.wixblog.common.VersionedAudit;
import com.tech.wixblog.common.exception.InvalidContentStateException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A working copy of a published story.
 * <p>
 * A published story is immutable, so an edit is staged here and only replaces the
 * published content once an administrator approves it. The working copy carries its
 * own copy of every editable field, which is what lets the author keep editing
 * while a previous version is live.
 * <p>
 * Its lifecycle is deliberately shorter than the story's:
 * <pre>
 *   EDITING ──submit──▶ IN_REVIEW ──approve──▶ (applied to the story)
 *                          └──reject───▶ EDITING
 * </pre>
 */
@Entity
@Table(
        name = "story_edit_drafts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_story_edit_drafts_story",
                        columnNames = "story_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class StoryEditDraft extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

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

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content", nullable = false, columnDefinition = "jsonb")
    private JsonNode content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EditStatus status = EditStatus.EDITING;

    /**
     * The cover image, as a scalar reference for the same reason as on
     * {@link Story}.
     */
    @Column(name = "cover_media_asset_id")
    private UUID coverMediaAssetId;

    /**
     * Whether the edited version keeps comments open.
     * <p>
     * Carried on the draft so that approving an edit applies the author's choice
     * rather than silently keeping whatever the published story had.
     */
    @Column(name = "allow_comments", nullable = false)
    private boolean allowComments = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "story_edit_tags",
            joinColumns = @JoinColumn(name = "edit_draft_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"),
            uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uk_story_edit_tags_draft_tag",
                            columnNames = {"edit_draft_id", "tag_id"}
                    )
            },
            indexes = {
                    @Index(name = "idx_story_edit_tags_tag", columnList = "tag_id")
            }
    )
    @BatchSize(size = 50)
    private Set<Tag> tags = new HashSet<>();

    /* ------------------------------------------------------------------ */
    /* State machine                                                       */
    /* ------------------------------------------------------------------ */

    /**
     * Sends the working copy for review.
     *
     * @throws InvalidContentStateException when the working copy is already under
     *                                      review
     */
    public void submitForReview () {
        if (status != EditStatus.EDITING) {
            throw new InvalidContentStateException(
                    "This edit working copy is already under review."
            );
        }
        this.status = EditStatus.IN_REVIEW;
    }

    /**
     * Returns a rejected working copy to editing so that its author can revise it.
     *
     * @throws InvalidContentStateException when the working copy is not under review
     */
    public void returnToEditing () {
        if (status != EditStatus.IN_REVIEW) {
            throw new InvalidContentStateException(
                    "Only an edit working copy under review can be returned to "
                            + "editing, but this one is " + status + "."
            );
        }
        this.status = EditStatus.EDITING;
    }

    public boolean isEditable () {
        return status == EditStatus.EDITING;
    }

    public boolean isUnderReview () {
        return status == EditStatus.IN_REVIEW;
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
}