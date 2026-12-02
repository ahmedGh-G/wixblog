package com.tech.wixblog.social.domain;

import com.tech.wixblog.common.VersionedAudit;
import com.tech.wixblog.identity.user.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "follows",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_follow_follower_following",
                        columnNames = {"follower_id", "following_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_follow_follower_status",
                        columnList = "follower_id, status"
                ),
                @Index(
                        name = "idx_following_status",
                        columnList = "following_id, status"
                )
        }
)
@Getter
@NoArgsConstructor
public class Follow extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "follower_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_follow_follower")
    )
    private User follower;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "following_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_follow_following")
    )
    private User following;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FollowStatus status;
    @Column(nullable = false)
    private Instant requestedAt;
    private Instant respondedAt;

    public Follow (User follower, User following) {
        if (follower.getId().equals(following.getId())) {
            throw new IllegalArgumentException(
                    "A user cannot follow themselves."
            );
        }
        this.follower = follower;
        this.following = following;
        this.status = FollowStatus.PENDING;
        this.requestedAt = Instant.now();
    }

    public void accept () {
        if (status != FollowStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending follow requests can be accepted."
            );
        }
        this.status = FollowStatus.ACCEPTED;
        this.respondedAt = Instant.now();
    }

    public void reject () {
        if (status != FollowStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending follow requests can be rejected."
            );
        }
        this.status = FollowStatus.REJECTED;
        this.respondedAt = Instant.now();
    }

    public void resubmit () {
        if (status != FollowStatus.REJECTED) {
            throw new IllegalStateException(
                    "Only rejected requests can be resubmitted."
            );
        }
        this.status = FollowStatus.PENDING;
        this.requestedAt = Instant.now();
        this.respondedAt = null;
    }

    public boolean isPending () {
        return status == FollowStatus.PENDING;
    }
}
