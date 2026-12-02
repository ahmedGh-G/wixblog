package com.tech.wixblog.identity.user.controller;

import com.tech.wixblog.identity.security.UserDetailsImpl;
import com.tech.wixblog.identity.user.dto.UserDetailUpdateRequest;
import com.tech.wixblog.identity.user.dto.UserDetailsResponse;
import com.tech.wixblog.identity.user.dto.UserProfileResponse;
import com.tech.wixblog.identity.user.dto.UserQueryParameters;
import com.tech.wixblog.identity.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Users",
        description = "The caller's own profile, and public profiles as seen by others."
)
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @Operation(
            summary = "Get the authenticated user's profile",
            description = "Includes private fields such as email and role."
    )
    @GetMapping("/me")
    public ResponseEntity<UserDetailsResponse> getConnectedUserProfileDetails (
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok().body(userService.getOwnAccount(
                requirePrincipal(userDetails).getId()));
    }

    @Operation(
            summary = "Update the authenticated user's account and profile",
            description = """
                    Partial update: only the fields present in the body are changed.
                    A field left out keeps its current value.
                    """
    )
    @PatchMapping("/me")
    public UserDetailsResponse updateConnectedUserProfile (
            @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody UserDetailUpdateRequest request
                                                          ) {
        return userService.updateConnectedUser(
                requirePrincipal(principal).getId(),
                request
                                              );
    }

    @Operation(
            summary = "Get a public profile by id",
            description = """
                    Public. A suspended or deactivated account reads as absent, and a
                    private profile is refused to anyone but its owner and administrators.
                    """
    )
    @GetMapping("/{id}")
    public ResponseEntity<UserDetailsResponse> getPublicUserId (
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return ResponseEntity.ok().body(userService.getPublicUserById(
                id, viewerId(principal), isAdmin(principal)));
    }

    @Operation(
            summary = "Get the full profile of a user",
            description = """
                    The profile view: biography, location, website, social links and
                    follower counters. Distinct from the account view, which carries the
                    email address and the roles.
                    """
    )
    @GetMapping("/{id}/profile")
    public ResponseEntity<UserProfileResponse> getUserProfile (
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return ResponseEntity.ok().body(userService.getUserProfile(
                id, viewerId(principal), isAdmin(principal)));
    }

    @Operation(
            summary = "Delete a user",
            description = """
                    Refused with 409 when the user still owns content, because their
                    stories, comments, follows and media all point at this row.
                    Deactivate the account instead to hide that content without
                    destroying it.
                    """
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserById (@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/email/{email}")
    public ResponseEntity<?> deleteUserByEmail (@Email @PathVariable String email) {
        userService.deleteUserByEmail(email);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<?> getPublicUserProfileDetails (
            @PathVariable String username,
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return ResponseEntity.ok().body(userService.getPublicUserByUsername(
                username, viewerId(principal), isAdmin(principal)));
    }

    @Operation(
            summary = "Search and filter user profiles",
            description = """
                    Supports global fuzzy searching across profile fields (username, email, names)
                    as well as fine-grained, advanced filtering criteria with full pagination support.
                    Inactive accounts are never listed, and private profiles are only listed for
                    their owner and for administrators.
                    """
    )
    @GetMapping("/search")
    public ResponseEntity<Page<UserDetailsResponse>> search (
            @ParameterObject UserQueryParameters params,
            @ParameterObject
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.ASC)
            Pageable pageable,
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return ResponseEntity.ok().body(userService.searchByKeyword(
                params, pageable, viewerId(principal), isAdmin(principal)));
    }

    /**
     * The id of the caller, or {@code null} for an anonymous request.
     */
    private Long viewerId (UserDetailsImpl principal) {
        return principal == null ? null : principal.getId();
    }

    /**
     * The caller of an endpoint that is only ever used by a signed-in user.
     * <p>
     * The security configuration guarantees that such an endpoint is reachable
     * only with a valid token, but the guarantee is enforced a layer away from
     * here. Refusing a missing principal explicitly turns the alternative — a
     * {@code NullPointerException} reported as a server error — into the 401 it
     * actually is.
     */
    private UserDetailsImpl requirePrincipal (UserDetailsImpl principal) {
        if (principal == null) {
            throw new InsufficientAuthenticationException(
                    "Authentication is required to access this resource."
            );
        }
        return principal;
    }

    private boolean isAdmin (UserDetailsImpl principal) {
        return principal != null
                && principal.getAuthorities()
                            .stream()
                            .anyMatch(authority -> "ROLE_ADMIN".equals(
                                    authority.getAuthority()));
    }
}
