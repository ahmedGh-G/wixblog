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
        name = "bookmarks",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_bookmark_user_story",
                        columnNames = {"user_id", "story_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_bookmark_user_created",
                        columnList = "user_id, created_at"
                ),
                @Index(
                        name = "idx_bookmark_story",
                        columnList = "story_id"
                )
        }
)
@Getter
@NoArgsConstructor
public class Bookmark extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

    public Bookmark (User user, Story story) {
        if (user == null) {
            throw new IllegalArgumentException(
                    "Bookmark owner cannot be null."
            );
        }
        if (story == null) {
            throw new IllegalArgumentException(
                    "Story cannot be null."
            );
        }
        this.user = user;
        this.story = story;
    }
}