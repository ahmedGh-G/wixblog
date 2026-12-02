package com.tech.wixblog.identity.user.domain;

import com.tech.wixblog.common.Audit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * A single external profile a user has published, for example a GitHub account or a
 * personal website.
 * <p>
 * A user may publish at most one link per platform per URL, and may publish several
 * links for the same platform as long as the URLs differ. The ordering is carried by
 * {@link #displayOrder}, so the client renders the links in the sequence the user
 * chose rather than in an arbitrary one.
 */
@Entity
@Table(
        name = "profile_social_links",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_profile_social_links_user_platform_url",
                        columnNames = {"user_id", "platform", "url"}
                )
        },
        indexes = {
                @Index(name = "idx_profile_social_links_user", columnList = "user_id")
        }
)
@Getter
@NoArgsConstructor
public class ProfileSocialLink extends Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, length = 20)
    @NotNull
    private SocialPlatform platform;

    @NotBlank
    @Size(max = 500)
    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @PositiveOrZero
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    public ProfileSocialLink (User user, SocialPlatform platform, String url, Integer displayOrder) {
        this.user = user;
        this.platform = platform;
        this.url = normalizeUrl(url);
        this.displayOrder = displayOrder == null || displayOrder < 0 ? 0 : displayOrder;
    }

    /**
     * Updates the mutable parts of the link.
     */
    public void update (SocialPlatform platform, String url, Integer displayOrder) {
        if (platform != null) {
            this.platform = platform;
        }
        if (url != null) {
            this.url = normalizeUrl(url);
        }
        if (displayOrder != null) {
            if (displayOrder < 0) {
                throw new IllegalArgumentException(
                        "Display order must be zero or greater."
                );
            }
            this.displayOrder = displayOrder;
        }
    }

    /**
     * Trims the URL and rejects a blank one. The URL is stored as supplied apart
     * from surrounding whitespace, because the client may legitimately send a
     * scheme-relative or protocol-less value and normalising the scheme here would
     * make the stored value disagree with what the user typed.
     */
    private String normalizeUrl (String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException(
                    "A social link URL cannot be blank."
            );
        }
        return url.trim();
    }
}
