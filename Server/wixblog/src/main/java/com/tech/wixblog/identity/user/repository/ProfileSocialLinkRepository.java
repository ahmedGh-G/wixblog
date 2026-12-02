package com.tech.wixblog.identity.user.repository;

import com.tech.wixblog.identity.user.domain.ProfileSocialLink;
import com.tech.wixblog.identity.user.domain.SocialPlatform;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProfileSocialLinkRepository
        extends JpaRepository<ProfileSocialLink, UUID> {

    List<ProfileSocialLink> findAllByUser_IdOrderByDisplayOrderAscIdAsc (Long userId);

    Optional<ProfileSocialLink> findByIdAndUser_Id (UUID id, Long userId);

    boolean existsByUser_IdAndPlatformAndUrl (Long userId,
                                              SocialPlatform platform,
                                              String url);

    long countByUser_Id (Long userId);

    void deleteAllByUser_Id (Long userId);
}
