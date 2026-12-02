package com.tech.wixblog.social.repository;

import com.tech.wixblog.social.domain.Follow;
import com.tech.wixblog.social.domain.FollowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface FollowRepository
        extends JpaRepository<Follow, UUID> {
    boolean existsByFollowerIdAndFollowing_Username (
            Long followerId,
            String followingUsername
                                                    );

    long countByFollowerId (
            Long followerId
                           );

    long countByFollowingId (
            Long followingId
                            );

    @Modifying
    @Query("DELETE FROM Follow f WHERE f.follower.id = :followerId AND f.following.username = :followingUsername")
    void unfollow (
            @Param("followerId") Long followerId,
            @Param("followingUsername") String followingUsername
                  );

    boolean deleteByFollowerIdAndFollowing_Username (
            Long followerId,
            String followingUsername
                                                    );

    Page<Follow> findByFollowingId (
            Long followingId,
            Pageable pageable
                                   );

    Page<Follow> findByFollowerId (
            Long followerId,
            Pageable pageable
                                  );

    long countByFollower_Username (String username);

    long countByFollowing_Username (String username);

    Page<Follow> findByFollowingUsername (String username, Pageable pageable);

    Page<Follow> findByFollowerUsername (String username, Pageable pageable);

    Optional<Follow> findByFollower_IdAndFollowing_Id (
            Long followerId,
            Long followingId
                                                      );

    boolean existsByFollower_IdAndFollowing_Id (
            Long followerId,
            Long followingId
                                               );

    Page<Follow> findAllByFollowing_IdAndStatus (
            Long followingId,
            FollowStatus status,
            Pageable pageable
                                                );

    Page<Follow> findAllByFollower_IdAndStatus (
            Long followerId,
            FollowStatus status,
            Pageable pageable
                                               );

    long countByFollowing_IdAndStatus (
            Long followingId,
            FollowStatus status
                                      );

    long countByFollower_IdAndStatus (
            Long followerId,
            FollowStatus status
                                     );
}

