package com.tech.wixblog.social.domain;

import com.tech.wixblog.common.VersionedAudit;
import com.tech.wixblog.identity.user.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(
        name = "comment_reactions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_comment_reaction_user_comment",
                        columnNames = {"user_id", "comment_id"}
                )
        },
        indexes = {
                @Index(name = "idx_comment_reaction_comment", columnList = "comment_id"),
                @Index(name = "idx_comment_reaction_type", columnList = "reaction_type_id")
        }
)
@Getter
@NoArgsConstructor
public class CommentReaction extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comment_id", nullable = false)
    private Comment comment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reaction_type_id", nullable = false)
    private ReactionType reactionType;

    public CommentReaction (
            User user,
            Comment comment,
            ReactionType reactionType
                           ) {
        this.user = user;
        this.comment = comment;
        this.reactionType = reactionType;
    }

    public void changeReactionType (ReactionType reactionType) {
        this.reactionType = reactionType;
    }
}