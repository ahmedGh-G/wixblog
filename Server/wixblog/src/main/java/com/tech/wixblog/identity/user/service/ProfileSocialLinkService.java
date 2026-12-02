package com.tech.wixblog.identity.user.service;

import com.tech.wixblog.common.exception.ContentConflictException;
import com.tech.wixblog.common.exception.ResourceNotFoundException;
import com.tech.wixblog.identity.user.domain.ProfileSocialLink;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.dto.ProfileSocialLinkRequest;
import com.tech.wixblog.identity.user.dto.ProfileSocialLinkResponse;
import com.tech.wixblog.identity.user.repository.ProfileSocialLinkRepository;
import com.tech.wixblog.identity.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Manages the external profile links a user has published.
 * <p>
 * A link always belongs to exactly one user, and the owner is the only one who may
 * change or remove it. Every lookup is therefore scoped by user id, so a link id
 * belonging to somebody else reads as absent rather than as forbidden.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProfileSocialLinkService {
    private final ProfileSocialLinkRepository profileSocialLinkRepository;
    private final UserRepository userRepository;

    /**
     * The links published by a user, in the order they chose.
     */
    public List<ProfileSocialLinkResponse> listForUser (Long userId) {
        return profileSocialLinkRepository.findAllByUser_IdOrderByDisplayOrderAscIdAsc(userId)
                                          .stream()
                                          .map(this::toResponse)
                                          .toList();
    }

    /**
     * Publishes a new link.
     */
    @Transactional
    public ProfileSocialLinkResponse create (Long userId,
                                             ProfileSocialLinkRequest request) {
        User user = requireUser(userId);
        if (profileSocialLinkRepository.existsByUser_IdAndPlatformAndUrl(
                userId, request.platform(), request.url().trim())) {
            throw new ContentConflictException(
                    "This social link has already been published."
            );
        }
        int displayOrder = request.displayOrder() != null
                ? request.displayOrder()
                : (int) profileSocialLinkRepository.countByUser_Id(userId);
        ProfileSocialLink link = new ProfileSocialLink(
                user, request.platform(), request.url(), displayOrder);
        return toResponse(profileSocialLinkRepository.save(link));
    }

    /**
     * Edits one of the caller's own links.
     */
    @Transactional
    public ProfileSocialLinkResponse update (Long userId,
                                             UUID linkId,
                                             ProfileSocialLinkRequest request) {
        ProfileSocialLink link = requireOwnedLink(userId, linkId);
        link.update(request.platform(), request.url(), request.displayOrder());
        return toResponse(profileSocialLinkRepository.save(link));
    }

    /**
     * Removes one of the caller's own links.
     */
    @Transactional
    public void delete (Long userId, UUID linkId) {
        ProfileSocialLink link = requireOwnedLink(userId, linkId);
        profileSocialLinkRepository.delete(link);
    }

    private ProfileSocialLink requireOwnedLink (Long userId, UUID linkId) {
        return profileSocialLinkRepository.findByIdAndUser_Id(linkId, userId)
                                          .orElseThrow(() -> new ResourceNotFoundException(
                                                  "Social link not found."));
    }

    private User requireUser (Long userId) {
        return userRepository.findById(userId)
                             .orElseThrow(() -> new ResourceNotFoundException(
                                     "User not found with id " + userId));
    }

    private ProfileSocialLinkResponse toResponse (ProfileSocialLink link) {
        return new ProfileSocialLinkResponse(
                link.getId(),
                link.getPlatform(),
                link.getUrl(),
                link.getDisplayOrder()
        );
    }
}
