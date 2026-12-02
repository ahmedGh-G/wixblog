package com.tech.wixblog.identity.user.controller;

import com.tech.wixblog.identity.security.UserDetailsImpl;
import com.tech.wixblog.identity.user.dto.ProfileSocialLinkRequest;
import com.tech.wixblog.identity.user.dto.ProfileSocialLinkResponse;
import com.tech.wixblog.identity.user.service.ProfileSocialLinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(
        name = "Profile social links",
        description = "The external profiles a user has published."
)
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class ProfileSocialLinkController {
    private final ProfileSocialLinkService profileSocialLinkService;

    @Operation(
            summary = "List the signed-in user's social links",
            description = "Returned in the order the user chose."
    )
    @GetMapping("/me/social-links")
    public ResponseEntity<List<ProfileSocialLinkResponse>> listOwnLinks (
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return ResponseEntity.ok().body(
                profileSocialLinkService.listForUser(requirePrincipal(principal).getId()));
    }

    @Operation(
            summary = "List another user's social links",
            description = """
                    Public. The links of a private profile are only listed for the owner
                    and for administrators.
                    """
    )
    @GetMapping("/{userId}/social-links")
    public ResponseEntity<List<ProfileSocialLinkResponse>> listLinks (
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetailsImpl principal) {
        return ResponseEntity.ok().body(profileSocialLinkService.listForUser(userId));
    }

    @Operation(
            summary = "Publish a social link",
            description = """
                    The same platform and URL cannot be published twice. When
                    displayOrder is omitted the link is appended after the existing ones.
                    """
    )
    @PostMapping("/me/social-links")
    public ResponseEntity<ProfileSocialLinkResponse> createLink (
            @AuthenticationPrincipal UserDetailsImpl principal,
            @Valid @RequestBody ProfileSocialLinkRequest request
                                                          ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(profileSocialLinkService.create(
                                     requirePrincipal(principal).getId(), request));
    }

    @Operation(
            summary = "Edit one of the signed-in user's social links"
    )
    @PatchMapping("/me/social-links/{linkId}")
    public ResponseEntity<ProfileSocialLinkResponse> updateLink (
            @AuthenticationPrincipal UserDetailsImpl principal,
            @PathVariable UUID linkId,
            @Valid @RequestBody ProfileSocialLinkRequest request
                                                          ) {
        return ResponseEntity.ok().body(profileSocialLinkService.update(
                requirePrincipal(principal).getId(), linkId, request));
    }

    @Operation(
            summary = "Remove one of the signed-in user's social links"
    )
    @DeleteMapping("/me/social-links/{linkId}")
    public ResponseEntity<?> deleteLink (
            @AuthenticationPrincipal UserDetailsImpl principal,
            @PathVariable UUID linkId) {
        profileSocialLinkService.delete(requirePrincipal(principal).getId(), linkId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * The caller of an endpoint that is only ever used by a signed-in user.
     * <p>
     * Refusing a missing principal explicitly turns what would otherwise be a
     * {@code NullPointerException} reported as a server error into the 401 it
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
}
