package com.tech.wixblog.social.service;

import com.tech.wixblog.social.domain.Follow;
import com.tech.wixblog.social.domain.FollowStatus;
import com.tech.wixblog.social.dto.FollowResponse;
import com.tech.wixblog.social.mapper.FollowMapper;
import com.tech.wixblog.social.repository.FollowRepository;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FollowService {
    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final FollowMapper followMapper;

    @Transactional
    public FollowResponse requestFollow (
            Long followerId,
            Long targetUserId
                                        ) {
        if (followerId.equals(targetUserId)) {
            throw new IllegalArgumentException(
                    "A user cannot follow themselves."
            );
        }
        User follower = getUser(followerId);
        User target = getUser(targetUserId);
        var existing = followRepository
                .findByFollower_IdAndFollowing_Id(
                        followerId,
                        targetUserId
                                                 );
        if (existing.isPresent()) {
            Follow follow = existing.get();
            if (follow.getStatus() == FollowStatus.REJECTED) {
                follow.resubmit();
                return followMapper.toResponse(follow);
            }
            throw new IllegalStateException(
                    "A pending or accepted follow relationship already exists."
            );
        }
        Follow follow = new Follow(follower, target);
        Follow savedFollow = followRepository.save(follow);
        return followMapper.toResponse(savedFollow);
    }

    @Transactional
    public FollowResponse acceptRequest (
            UUID followId,
            Long currentUserId
                                        ) {
        Follow follow = getFollow(followId);
        verifyRecipient(follow, currentUserId);
        follow.accept();
        return followMapper.toResponse(follow);
    }

    @Transactional
    public FollowResponse rejectRequest (
            UUID followId,
            Long currentUserId
                                        ) {
        Follow follow = getFollow(followId);
        verifyRecipient(follow, currentUserId);
        follow.reject();
        return followMapper.toResponse(follow);
    }

    @Transactional
    public void unfollow (
            Long currentUserId,
            Long targetUserId
                         ) {
        Follow follow = getFollowByUsers(
                currentUserId,
                targetUserId
                                        );
        if (follow.getStatus() != FollowStatus.ACCEPTED) {
            throw new IllegalStateException(
                    "Only accepted relationships can be unfollowed."
            );
        }
        followRepository.delete(follow);
    }

    @Transactional
    public void cancelRequest (
            Long currentUserId,
            Long targetUserId
                              ) {
        Follow follow = getFollowByUsers(
                currentUserId,
                targetUserId
                                        );
        if (follow.getStatus() != FollowStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be cancelled."
            );
        }
        followRepository.delete(follow);
    }

    public Page<FollowResponse> getFollowers (
            Long userId,
            Pageable pageable
                                             ) {
        return followRepository
                .findAllByFollowing_IdAndStatus(
                        userId,
                        FollowStatus.ACCEPTED,
                        pageable
                                               )
                .map(followMapper::toResponse);
    }

    public Page<FollowResponse> getFollowing (
            Long userId,
            Pageable pageable
                                             ) {
        return followRepository
                .findAllByFollower_IdAndStatus(
                        userId,
                        FollowStatus.ACCEPTED,
                        pageable
                                              )
                .map(followMapper::toResponse);
    }

    public Page<FollowResponse> getPendingRequests (
            Long currentUserId,
            Pageable pageable
                                                   ) {
        return followRepository
                .findAllByFollowing_IdAndStatus(
                        currentUserId,
                        FollowStatus.PENDING,
                        pageable
                                               )
                .map(followMapper::toResponse);
    }

    private User getUser (Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found: " + userId
                ));
    }

    private Follow getFollow (UUID
                                      followId) {
        return followRepository.findById(followId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Follow relationship not found: " + followId
                ));
    }

    private Follow getFollowByUsers (
            Long followerId,
            Long followingId
                                    ) {
        return followRepository
                .findByFollower_IdAndFollowing_Id(
                        followerId,
                        followingId
                                                 )
                .orElseThrow(() -> new EntityNotFoundException(
                        "Follow relationship not found."
                ));
    }

    private void verifyRecipient (Follow follow, Long currentUserId) {
        if (!follow.getFollowing().getId().equals(currentUserId)) {
            throw new AccessDeniedException(
                    "You are not authorized to manage this follow request."
            );
        }
    }
}
