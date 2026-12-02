package com.tech.wixblog.social.controller;

import com.tech.wixblog.identity.security.UserDetailsImpl;
import com.tech.wixblog.social.dto.FollowResponse;
import com.tech.wixblog.social.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/follow")
@RequiredArgsConstructor
public class FollowController {
    private final FollowService followService;

    @PostMapping("/user/{targetUserId}")
    @ResponseStatus(HttpStatus.CREATED)
    public FollowResponse requestFollow (
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                        ) {
        return followService.requestFollow(
                userDetails.getId(),
                targetUserId
                                          );
    }

    @DeleteMapping("/user/{targetUserId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollow (
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                         ) {
        followService.unfollow(userDetails.getId(), targetUserId);
    }

    @DeleteMapping("/user/{targetUserId}/request")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelFollowRequest (
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                    ) {
        followService.cancelRequest(userDetails.getId(), targetUserId);
    }

    @PatchMapping("/{followId}/accept")
    public FollowResponse acceptRequest (
            @PathVariable UUID followId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                        ) {
        return followService.acceptRequest(followId, userDetails.getId());
    }

    @PatchMapping("/{followId}/reject")
    public FollowResponse rejectRequest (
            @PathVariable UUID followId,
            @AuthenticationPrincipal UserDetailsImpl userDetails
                                        ) {
        return followService.rejectRequest(followId, userDetails.getId());
    }

    @GetMapping("/user/{userId}/followers")
    public Page<FollowResponse> getFollowers (
            @PathVariable Long userId,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
                                             ) {
        return followService.getFollowers(userId, pageable);
    }

    @GetMapping("/user/{userId}/following")
    public Page<FollowResponse> getFollowing (
            @PathVariable Long userId,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
                                             ) {
        return followService.getFollowing(userId, pageable);
    }

    @GetMapping("/requests/received")
    public Page<FollowResponse> getPendingRequests (
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
                                                   ) {
        return followService.getPendingRequests(userDetails.getId(), pageable);
    }
}
