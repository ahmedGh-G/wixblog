package com.tech.wixblog.identity.user.dto;

import com.tech.wixblog.common.validation.StrongPassword;
import com.tech.wixblog.identity.user.domain.ProfileVisibility;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/**
 * A partial update of the signed-in user's own account and profile.
 * <p>
 * Every field is optional and a {@code null} means "leave it as it is", so the
 * client can patch one attribute without sending the whole profile back.
 */
public record UserDetailUpdateRequest(
        @Size(max = 20) String username,
        @Email @Size(max = 50) String email,
        @StrongPassword String password,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        LocalDate dateOfBirth,
        @Size(max = 5000) String bio,
        @Size(max = 255) String location,
        @Size(max = 500) String websiteUrl,
        ProfileVisibility visibility,
        UUID avatarMediaAssetId
) {
}
