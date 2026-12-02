package com.tech.wixblog.identity.user.dto;

import com.tech.wixblog.identity.user.domain.ProfileVisibility;

import java.time.LocalDate;
import java.util.UUID;

public record UserProfileDto(String firstName,
                              String lastName,
                              LocalDate birthDate,
                              String bio,
                              String location,
                              String websiteUrl,
                              ProfileVisibility visibility,
                              UUID avatarMediaAssetId) {
}
