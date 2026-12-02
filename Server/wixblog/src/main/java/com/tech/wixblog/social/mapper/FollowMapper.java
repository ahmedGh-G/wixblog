package com.tech.wixblog.social.mapper;

import com.tech.wixblog.social.domain.Follow;
import com.tech.wixblog.social.dto.FollowResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FollowMapper {

    @Mapping(target = "followerId", source = "follower.id")
    @Mapping(target = "followerUsername", source = "follower.username")
    @Mapping(target = "followingId", source = "following.id")
    @Mapping(target = "followingUsername", source = "following.username")
    FollowResponse toResponse (Follow follow);
}
