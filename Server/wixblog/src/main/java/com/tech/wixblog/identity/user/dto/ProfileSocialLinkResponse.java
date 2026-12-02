package com.tech.wixblog.identity.user.dto;

import com.tech.wixblog.identity.user.domain.SocialPlatform;

import java.util.UUID;

public record ProfileSocialLinkResponse(UUID id,
                                         SocialPlatform platform,
                                         String url,
                                         Integer displayOrder) {
}
