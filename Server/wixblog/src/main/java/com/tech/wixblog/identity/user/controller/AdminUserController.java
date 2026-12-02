package com.tech.wixblog.identity.user.controller;

import com.tech.wixblog.identity.user.dto.UserDetailsResponse;
import com.tech.wixblog.identity.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrative operations on user accounts.
 * <p>
 * These live under {@code /admin/**}, which the security configuration already
 * restricts to the {@code ADMIN} role. That is where the authority is enforced:
 * there is no method-level annotation on these endpoints.
 */
@Tag(
        name = "Administration",
        description = "Administrative operations on user accounts."
)
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserService userService;

    @Operation(
            summary = "Suspend a user account",
            description = """
                    The user can no longer sign in, and their content is hidden from
                    public reads. The account and its content are retained, so this is
                    reversible.
                    """
    )
    @PostMapping("/{id}/suspend")
    public ResponseEntity<UserDetailsResponse> suspend (@PathVariable Long id) {
        return ResponseEntity.ok().body(userService.suspend(id));
    }

    @Operation(
            summary = "Reactivate a user account",
            description = """
                    Returns a suspended or deactivated account to service. Only an
                    administrator can do this: a suspended user cannot sign in, so they
                    cannot reach the endpoint that would let them reverse the decision.
                    """
    )
    @PostMapping("/{id}/reactivate")
    public ResponseEntity<UserDetailsResponse> reactivate (@PathVariable Long id) {
        return ResponseEntity.ok().body(userService.reactivate(id));
    }

    @Operation(
            summary = "Deactivate a user account",
            description = """
                    The account is closed: the user can no longer sign in and their
                    content is hidden. The row is retained so the content and review
                    history that point at it keep their referents.
                    """
    )
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<UserDetailsResponse> deactivate (@PathVariable Long id) {
        return ResponseEntity.ok().body(userService.deactivate(id));
    }
}
