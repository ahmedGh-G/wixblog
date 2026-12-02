package com.tech.wixblog.social.domain;

import com.tech.wixblog.common.VersionedAudit;
import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.identity.user.domain.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "comments",
        indexes = {
                @Index(name = "idx_comment_story", columnList = "story_id"),
                @Index(name = "idx_comment_parent", columnList = "parent_comment_id"),
                @Index(name = "idx_comment_author", columnList = "author_id")
        }
)
@Getter
@NoArgsConstructor
public class Comment extends VersionedAudit {
    @OneToMany(
            mappedBy = "parentComment",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true
    )
    private final List<Comment> replies = new ArrayList<>();
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @NotBlank
    @Size(max = 5000)
    @Column(nullable = false, length = 5000)
    private String content;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "story_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_comments_story")
    )
    private Story story;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "author_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_comments_author")
    )
    private User author;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private Comment parentComment;

    public Comment (String content, Story story, User author, Comment parentComment) {
        this.content = content;
        this.story = story;
        this.author = author;
        this.parentComment = parentComment;
    }

    public void updateContent (String content) {
        this.content = validateContent(content);
    }

    public void addReply (Comment reply) {
        if (reply == null) {
            throw new IllegalArgumentException("Reply cannot be null.");
        }
        if (reply.getParentComment() != this) {
            throw new IllegalArgumentException(
                    "Reply must reference this comment as its parent."
            );
        }
        replies.add(reply);
    }

    private String validateContent (String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "Comment content cannot be blank."
            );
        }
        if (content.length() > 5000) {
            throw new IllegalArgumentException(
                    "Comment content cannot exceed 5000 characters."
            );
        }
        return content.trim();
    }
}
