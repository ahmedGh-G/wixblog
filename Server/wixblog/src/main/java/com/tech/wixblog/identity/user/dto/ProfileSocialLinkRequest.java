package com.tech.wixblog.identity.user.dto;

import com.tech.wixblog.identity.user.domain.SocialPlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * A social link the signed-in user wants to publish.
 * <p>
 * {@code displayOrder} is optional; when it is omitted the link is appended after
 * the ones already published.
 */
public record ProfileSocialLinkRequest(
        @NotNull SocialPlatform platform,
        @NotBlank @Size(max = 500) String url,
        @PositiveOrZero Integer displayOrder
) {
}
