package com.tech.wixblog.identity.user.domain;

import com.tech.wixblog.common.VersionedAudit;
import jakarta.persistence.*;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * The public-facing half of a user account.
 * <p>
 * The profile shares the user's primary key, so its id is the user's id. That keeps
 * the one-to-one relationship free of a second identifier and makes the join
 * explicit in every table that references the profile.
 */
@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Table(name = "user_profiles")
public class UserProfile extends VersionedAudit {
    @Id
    @Column(name = "user_id")
    private Long userId;
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
    @Column(
            name = "first_name"
    )
    private String firstName;
    @Column(
            name = "last_name"
    )
    private String lastName;
    @Past(message = "Date of birth must be in the past")
    @Column(
            name = "Date_Of_Birth"
    )
    private LocalDate dateOfBirth;
    @Column(
            name = "bio", length = 5000
    )
    private String bio;
    /**
     * Where the user is based, in free text. Not validated against a country
     * list: the platform is deliberately not a geography service.
     */
    @Column(
            name = "location", length = 255
    )
    private String location;
    /**
     * The user's personal site.
     */
    @Column(
            name = "website_url", length = 500
    )
    private String websiteUrl;
    /**
     * Who may see this profile. Defaults to {@link ProfileVisibility#PUBLIC}.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 20)
    private ProfileVisibility visibility = ProfileVisibility.PUBLIC;
    /**
     * The media asset used as the profile picture.
     * <p>
     * A scalar reference rather than an association: the asset may be removed by
     * the media module without a foreign key veto, and the profile simply falls
     * back to the default picture.
     */
    @Column(
            name = "avatar_media_asset_id"
    )
    private UUID avatarMediaAssetId;

    public UserProfile (User user, String firstName, String lastName) {
        this.user = user;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public UserProfile (User user) {
        this.user = user;
    }

    /**
     * Applies a profile edit.
     * <p>
     * Only the fields the caller actually supplied are touched: {@code null} means
     * "leave this alone", which is what lets a client patch a single field without
     * having to send the whole profile back.
     */
    public void updateProfile (
            String firstName,
            String lastName,
            LocalDate dateOfBirth,
            String bio,
            String location,
            String websiteUrl,
            ProfileVisibility visibility,
            UUID avatarMediaAssetId
                                  ) {
        if (firstName != null) {
            this.firstName = firstName;
        }
        if (lastName != null) {
            this.lastName = lastName;
        }
        if (dateOfBirth != null) {
            this.dateOfBirth = dateOfBirth;
        }
        if (bio != null) {
            this.bio = bio;
        }
        if (location != null) {
            this.location = location;
        }
        if (websiteUrl != null) {
            this.websiteUrl = websiteUrl;
        }
        if (visibility != null) {
            this.visibility = visibility;
        }
        if (avatarMediaAssetId != null) {
            this.avatarMediaAssetId = avatarMediaAssetId;
        }
    }

    /**
     * Whether the profile is visible to anyone other than its owner.
     */
    public boolean isPrivate () {
        return visibility == ProfileVisibility.PRIVATE;
    }
}
