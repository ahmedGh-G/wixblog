package com.tech.wixblog.social.domain;

import com.tech.wixblog.common.VersionedAudit;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.identity.user.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(
        name = "story_reactions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_story_reaction_user_story",
                        columnNames = {"user_id", "story_id"}
                )
        },
        indexes = {
                @Index(name = "idx_story_reaction_story", columnList = "story_id"),
                @Index(name = "idx_story_reaction_type", columnList = "reaction_type_id")
        }
)
@Getter
@NoArgsConstructor
public class StoryReaction extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reaction_type_id", nullable = false)
    private ReactionType reactionType;

    public StoryReaction (
            User user,
            Story story,
            ReactionType reactionType
                         ) {
        this.user = user;
        this.story = story;
        this.reactionType = reactionType;
    }

    public void changeReactionType (ReactionType reactionType) {
        this.reactionType = reactionType;
    }
}