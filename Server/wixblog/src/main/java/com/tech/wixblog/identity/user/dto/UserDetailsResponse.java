package com.tech.wixblog.identity.user.dto;

import com.tech.wixblog.identity.user.domain.UserStatus;

import java.time.Instant;
import java.util.Set;

public record UserDetailsResponse(String username, String email, Set<String> roles,
                                  UserProfileDto userProfile,
                                  UserStatus status,
                                  long followingCount,
                                  long followersCount,
                                  Instant createdAt,
                                  Instant updatedAt) {
}
