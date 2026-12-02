package com.tech.wixblog.content.domain;

import com.tech.wixblog.common.VersionedAudit;
import com.tech.wixblog.identity.user.domain.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "tag_suggestions",
        indexes = {
                @Index(name = "idx_tag_suggestions_status", columnList = "status"),
                @Index(name = "idx_tag_suggestions_author", columnList = "author_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class TagSuggestion extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String name;
    @Size(max = 300)
    @Column(length = 300)
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TagSuggestionStatus status = TagSuggestionStatus.PENDING;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;
    @Column(name = "reviewed_at")
    private Instant reviewedAt;
    @Size(max = 500)
    @Column(name = "review_feedback", length = 500)
    private String reviewFeedback;
}