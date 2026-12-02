package com.tech.wixblog.identity.auth.service;

import com.tech.wixblog.identity.auth.domain.RefreshToken;
import com.tech.wixblog.identity.auth.dto.JwtResponse;
import com.tech.wixblog.identity.auth.dto.RegisterRequest;
import com.tech.wixblog.identity.auth.dto.TokenRefreshRequest;
import com.tech.wixblog.identity.auth.dto.TokenRefreshResponse;
import com.tech.wixblog.common.exception.ResourceAlreadyExistsException;
import com.tech.wixblog.common.exception.TokenRefreshException;
import com.tech.wixblog.identity.security.UserDetailsImpl;
import com.tech.wixblog.identity.security.jwt.JwtUtils;
import com.tech.wixblog.identity.user.domain.ERole;
import com.tech.wixblog.identity.user.domain.Role;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.domain.UserProfile;
import com.tech.wixblog.identity.user.repository.RoleRepository;
import com.tech.wixblog.identity.user.repository.UserProfileRepository;
import com.tech.wixblog.identity.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthenticationService {
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    RoleRepository roleRepository;
    @Autowired
    PasswordEncoder encoder;
    @Autowired
    JwtUtils jwtUtils;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RefreshTokenService refreshTokenService;
    @Autowired
    private UserProfileRepository userProfileRepository;




    /*
     */

    /**
     * Extracts the caller's identifier from the authenticated principal.
     * <p>
     * A principal whose name is not a UUID cannot be mapped to a user, so this is
     * reported as an authentication failure (401) rather than as an internal error. It
     * previously threw {@code IllegalStateException}, which no handler mapped and
     * therefore surfaced as a 500 on what is in practice a bad-credential condition.
     */
    public UUID getAuthenticatedUserId (Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new InsufficientAuthenticationException(
                    "User is not authenticated"
            );
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InsufficientAuthenticationException(
                    "The authentication principal name is not a valid UUID string."
            );
        }
    }

    public void registerUser (@Valid @RequestBody RegisterRequest request) {
        userRepository.findByUsername(request.username()).ifPresent(username -> {
            throw new ResourceAlreadyExistsException("Error: Username is already taken!");
        });
        userRepository.findByEmailIgnoreCase(request.email()).ifPresent(email -> {
            throw new ResourceAlreadyExistsException("Error : Email is already in use!");
        });
        // Create new user's account
        User user = new User(request.username(),
                             request.email(),
                             encoder.encode(request.password()));
        /*
         * Every account is created with the USER role, and only with the USER role.
         *
         * The roles used to be taken from the request body, which meant any caller
         * could send {"roles": ["admin"]} and be granted an administrator account.
         * Roles are no longer client-settable at all: an administrator account is
         * created by promoting the user out of band, and the request's roles field
         * is ignored.
         */
        Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);
        userRepository.save(user);
        UserProfile profile = new UserProfile(user);
        userProfileRepository.save(profile);


    }

    @Transactional
    public TokenRefreshResponse refreshtoken (TokenRefreshRequest request) {
        String requestRefreshToken = request.refreshToken();
        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = jwtUtils.generateTokenFromUserName(user.getUsername());
                    return new TokenRefreshResponse(token, requestRefreshToken);
                })
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken,
                                                             "Refresh token is not in database!"));
    }

    @Transactional
    public JwtResponse authenticateUser (String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtils.generateJwtToken(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());
        /*
         * Record the sign-in on the account. This is the only place a successful
         * authentication is observed, so it is the only place the timestamp can be
         * trusted.
         */
        userRepository.findById(userDetails.getId()).ifPresent(User::recordLogin);
        return JwtResponse.to(
                token,
                refreshToken.getToken(),
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                roles);
    }


}

