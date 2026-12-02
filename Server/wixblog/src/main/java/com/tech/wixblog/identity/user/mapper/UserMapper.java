package com.tech.wixblog.identity.user.mapper;

import com.tech.wixblog.identity.user.domain.Role;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.domain.UserProfile;
import com.tech.wixblog.identity.user.dto.UserDetailUpdateRequest;
import com.tech.wixblog.identity.user.dto.UserDetailsResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(source = "userProfile.firstName", target = "userProfile.firstName")
    @Mapping(source = "userProfile.lastName", target = "userProfile.lastName")
    @Mapping(source = "userProfile.bio", target = "userProfile.bio")
    @Mapping(source = "userProfile.dateOfBirth", target = "userProfile.birthDate")
    @Mapping(source = "userProfile.location", target = "userProfile.location")
    @Mapping(source = "userProfile.websiteUrl", target = "userProfile.websiteUrl")
    @Mapping(source = "userProfile.visibility", target = "userProfile.visibility")
    @Mapping(source = "userProfile.avatarMediaAssetId", target = "userProfile.avatarMediaAssetId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.createdAt", target = "createdAt")
    @Mapping(source = "user.updatedAt", target = "updatedAt")
    @Mapping(source = "user.followingCount", target = "followingCount")
    @Mapping(source = "user.followerCount", target = "followersCount")
    UserDetailsResponse toResponse (User user, UserProfile userProfile);

    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "deactivatedAt", ignore = true)
    @Mapping(target = "followingCount", ignore = true)
    @Mapping(target = "followerCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateUserDetails (UserDetailUpdateRequest request,
                            @MappingTarget User user
                           );

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateProfile (UserDetailUpdateRequest request,
                        @MappingTarget UserProfile profile
                       );

    default String roleToString (Role role) {
        if (role == null || role.getName() == null) {
            return null;
        }
        return role.getName().name();
    }
}
