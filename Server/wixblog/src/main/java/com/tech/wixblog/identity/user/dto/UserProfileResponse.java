package com.tech.wixblog.identity.user.dto;

import com.tech.wixblog.identity.user.domain.ProfileVisibility;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * The full profile of a user, as returned by {@code GET /user/{id}/profile}.
 * <p>
 * Distinct from {@link UserDetailsResponse}: that one is the account view, which
 * carries the email address and the roles and is what the owner and administrators
 * see. This one is the profile view, which carries the social links and the
 * counters and is what other people see.
 */
public record UserProfileResponse(Long userId,
                                  String username,
                                  String firstName,
                                  String lastName,
                                  LocalDate dateOfBirth,
                                  String bio,
                                  String location,
                                  String websiteUrl,
                                  ProfileVisibility visibility,
                                  UUID avatarMediaAssetId,
                                  List<ProfileSocialLinkResponse> socialLinks,
                                  long followingCount,
                                  long followersCount,
                                  Instant createdAt,
                                  Instant updatedAt) {
}
