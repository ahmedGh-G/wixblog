package com.tech.wixblog.identity.user.domain;

/**
 * Platforms a {@link ProfileSocialLink} can point at.
 * <p>
 * {@link #WEBSITE} and {@link #OTHER} are the escape hatches: a personal site that
 * is not one of the listed networks goes under {@code OTHER}.
 */
public enum SocialPlatform {

    WEBSITE,
    LINKEDIN,
    GITHUB,
    X,
    INSTAGRAM,
    YOUTUBE,
    OTHER
}
