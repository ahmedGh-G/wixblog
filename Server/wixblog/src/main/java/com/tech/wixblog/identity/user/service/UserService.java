package com.tech.wixblog.identity.user.service;

import com.tech.wixblog.common.exception.ContentConflictException;
import com.tech.wixblog.common.exception.ContentForbiddenException;
import com.tech.wixblog.common.exception.ResourceNotFoundException;
import com.tech.wixblog.identity.auth.repository.RefreshTokenRepository;
import com.tech.wixblog.identity.user.domain.ProfileVisibility;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.domain.UserProfile;
import com.tech.wixblog.identity.user.dto.ProfileSocialLinkResponse;
import com.tech.wixblog.identity.user.dto.UserDetailUpdateRequest;
import com.tech.wixblog.identity.user.dto.UserDetailsResponse;
import com.tech.wixblog.identity.user.dto.UserProfileResponse;
import com.tech.wixblog.identity.user.dto.UserQueryParameters;
import com.tech.wixblog.identity.user.mapper.UserMapper;
import com.tech.wixblog.identity.user.repository.ProfileSocialLinkRepository;
import com.tech.wixblog.identity.user.repository.UserProfileRepository;
import com.tech.wixblog.identity.user.repository.UserRepository;
import com.tech.wixblog.identity.user.repository.UserSpecification;
import com.tech.wixblog.media.service.MediaService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final ProfileSocialLinkRepository profileSocialLinkRepository;
    private final MediaService mediaService;
    private final UserMapper userMapper;
    private final RefreshTokenRepository refreshTokenRepository;

    /* ------------------------------------------------------------------ */
    /* Reads                                                              */
    /* ------------------------------------------------------------------ */

    /**
     * The signed-in user's own account. Always visible to them, whatever their
     * status is.
     */
    public UserDetailsResponse getOwnAccount (Long userId) {
        User user = requireUser(userId);
        return userMapper.toResponse(user, user.getProfile());
    }

    /**
     * A user's public account view, looked up by username.
     */
    public UserDetailsResponse getPublicUserByUsername (String username,
                                                        Long requesterId,
                                                        boolean requesterIsAdmin) {
        User user = userRepository.findByUsername(username).orElseThrow(
                () -> new UsernameNotFoundException(
                        "user not found with username:" + username));
        requireReadable(user, requesterId, requesterIsAdmin);
        return userMapper.toResponse(user, user.getProfile());
    }

    /**
     * A user's public account view, looked up by id.
     */
    public UserDetailsResponse getPublicUserById (Long userId,
                                                  Long requesterId,
                                                  boolean requesterIsAdmin) {
        User user = requireUser(userId);
        requireReadable(user, requesterId, requesterIsAdmin);
        return userMapper.toResponse(user, user.getProfile());
    }

    /**
     * The full profile of a user, including the social links they published.
     */
    public UserProfileResponse getUserProfile (Long userId,
                                                Long requesterId,
                                                boolean requesterIsAdmin) {
        User user = requireUser(userId);
        requireReadable(user, requesterId, requesterIsAdmin);
        UserProfile profile = user.getProfile();
        List<ProfileSocialLinkResponse> socialLinks =
                profileSocialLinkRepository.findAllByUser_IdOrderByDisplayOrderAscIdAsc(userId)
                                            .stream()
                                            .map(link -> new ProfileSocialLinkResponse(
                                                    link.getId(),
                                                    link.getPlatform(),
                                                    link.getUrl(),
                                                    link.getDisplayOrder()))
                                            .toList();
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                profile == null ? null : profile.getFirstName(),
                profile == null ? null : profile.getLastName(),
                profile == null ? null : profile.getDateOfBirth(),
                profile == null ? null : profile.getBio(),
                profile == null ? null : profile.getLocation(),
                profile == null ? null : profile.getWebsiteUrl(),
                profile == null ? ProfileVisibility.PUBLIC : profile.getVisibility(),
                profile == null ? null : profile.getAvatarMediaAssetId(),
                socialLinks,
                user.getFollowingCount(),
                user.getFollowerCount(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    /**
     * Searches user profiles.
     * <p>
     * Inactive accounts are never listed, and a private profile is only listed for
     * its owner and for administrators.
     */
    public Page<UserDetailsResponse> searchByKeyword (UserQueryParameters params,
                                                      Pageable pageable,
                                                      Long requesterId,
                                                      boolean requesterIsAdmin) {
        Specification<User> specification =
                UserSpecification.buildQuery(params, requesterId, requesterIsAdmin);
        return userRepository.findAll(specification, pageable).map(
                user -> userMapper.toResponse(user, user.getProfile()));
    }

    /* ------------------------------------------------------------------ */
    /* Writes                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * Applies a partial update to the signed-in user's account and profile.
     */
    @Transactional
    public UserDetailsResponse updateConnectedUser (Long userId,
                                                   UserDetailUpdateRequest request
                                                  ) {
        User user = requireUser(userId);
        if (!hasUpdates(request)) {
            throw new IllegalArgumentException(
                    "At least one field must be provided"
            );
        }
        if (request.username() != null) {
            if (request.username().isBlank()) {
                throw new IllegalArgumentException(
                        "Username must not be blank"
                );
            }
            if (userRepository.existsByUsernameAndIdNot(
                    request.username(), userId)) {
                throw new IllegalArgumentException(
                        "Username is already taken"
                );
            }
        }
        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new IllegalArgumentException(
                        "Email must not be blank"
                );
            }
            if (userRepository.existsByEmailAndIdNot(
                    request.email(), userId)) {
                throw new IllegalArgumentException(
                        "Email is already in use"
                );
            }
        }
        if (request.avatarMediaAssetId() != null) {
            mediaService.requireOwnedAsset(request.avatarMediaAssetId(), userId);
        }
        userMapper.updateUserDetails(request, user);
        UserProfile profile = user.getProfile();
        if (profile == null) {
            profile = new UserProfile(user);
            user.setProfile(profile);
        }
        userMapper.updateProfile(request, profile);
        userProfileRepository.save(profile);
        return userMapper.toResponse(user, profile);
    }

    /**
     * Temporarily disables an account.
     */
    @Transactional
    public UserDetailsResponse suspend (Long userId) {
        User user = requireUser(userId);
        user.suspend();
        userRepository.save(user);
        return userMapper.toResponse(user, user.getProfile());
    }

    /**
     * Returns a suspended or deactivated account to service.
     */
    @Transactional
    public UserDetailsResponse reactivate (Long userId) {
        User user = requireUser(userId);
        user.reactivate();
        userRepository.save(user);
        return userMapper.toResponse(user, user.getProfile());
    }

    /**
     * Closes an account. The row is kept so that the content and review history
     * pointing at this user keep their referents.
     */
    @Transactional
    public UserDetailsResponse deactivate (Long userId) {
        User user = requireUser(userId);
        user.deactivate();
        userRepository.save(user);
        return userMapper.toResponse(user, user.getProfile());
    }

    /**
     * Permanently removes an account.
     * <p>
     * A user who still owns content cannot be deleted: their stories, comments,
     * follows, bookmarks, reactions and media all point at this row. Rather than
     * silently cascading that content away, the delete is refused and the caller is
     * pointed at deactivation, which hides the content without destroying it.
     */
    @Transactional
    public void deleteUserById (Long id) {
        User user = requireUser(id);
        deleteUser(user);
    }

    /**
     * Permanently removes an account, looked up by email.
     */
    @Transactional
    public void deleteUserByEmail (String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "User not found with email: " + email));
        deleteUser(user);
    }

    /* ------------------------------------------------------------------ */
    /* Internals                                                          */
    /* ------------------------------------------------------------------ */

    private void deleteUser (User user) {
        // Everything that owns a foreign key to this user has to go first.
        refreshTokenRepository.deleteByUser(user);
        profileSocialLinkRepository.deleteAllByUser_Id(user.getId());
        /*
         * The profile is deliberately not deleted by hand. The user owns the
         * relationship, so Hibernate removes the profile row as part of deleting
         * the user. Deleting it here as well would make Hibernate issue a second
         * delete for a row that is already gone, which it reports as a stale-state
         * error rather than as the success it was.
         *
         * The roles are not cleared either. The user owns the user_roles join
         * table, so Hibernate removes those rows as part of the delete. Clearing
         * the collection first would mark the entity dirty and bump its @Version,
         * and the delete would then be issued as "delete ... where id = ? and
         * version = ?" against a version the database has not caught up with yet.
         */
        try {
            userRepository.delete(user);
            /*
             * The flush is what makes the foreign key violation surface here
             * rather than at commit time, where the handler could no longer
             * translate it into a 409.
             */
            userRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ContentConflictException(
                    "This user still owns content and cannot be deleted. "
                            + "Deactivate the account instead."
            );
        } catch (RuntimeException exception) {
            log.error("Failed to delete user {}", user.getId(), exception);
            throw exception;
        }
    }

    private User requireUser (Long userId) {
        return userRepository.findById(userId).orElseThrow(
                () -> new UsernameNotFoundException("User not found with id " + userId));
    }

    /**
     * Applies the visibility rules.
     * <p>
     * An inactive account is invisible: it reads as absent rather than as
     * forbidden, so that a stranger cannot learn that an id once belonged to
     * somebody. A private profile is visible only to its owner and to
     * administrators.
     */
    private void requireReadable (User user,
                                  Long requesterId,
                                  boolean requesterIsAdmin) {
        boolean isSelf = requesterId != null && Objects.equals(requesterId, user.getId());
        if (isSelf || requesterIsAdmin) {
            return;
        }
        if (!user.isActive()) {
            throw new ResourceNotFoundException("User not found with id " + user.getId());
        }
        UserProfile profile = user.getProfile();
        if (profile != null && profile.isPrivate()) {
            throw new ContentForbiddenException("This profile is private.");
        }
    }

    private boolean hasUpdates (UserDetailUpdateRequest request) {
        return request.username() != null
                || request.email() != null
                || request.password() != null
                || request.firstName() != null
                || request.lastName() != null
                || request.dateOfBirth() != null
                || request.bio() != null
                || request.location() != null
                || request.websiteUrl() != null
                || request.visibility() != null
                || request.avatarMediaAssetId() != null;
    }
}
