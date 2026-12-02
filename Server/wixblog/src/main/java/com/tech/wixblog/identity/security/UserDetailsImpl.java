package com.tech.wixblog.identity.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.domain.UserStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class UserDetailsImpl implements UserDetails {
    private static final long serialVersionUID = 1L;
    private final Long id;
    private final String username;
    private final String email;
    @JsonIgnore
    private final String password;
    private final UserStatus status;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl (Long id, String username, String email, String password,
                            UserStatus status,
                            Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.status = status;
        this.authorities = authorities;
    }

    public static UserDetailsImpl build (User user) {
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .collect(Collectors.toList());
        return new UserDetailsImpl(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                user.getStatus(),
                authorities);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities () {
        return authorities;
    }

    public Long getId () {
        return id;
    }

    public String getEmail () {
        return email;
    }

    public UserStatus getStatus () {
        return status;
    }

    @Override
    public String getPassword () {
        return password;
    }

    @Override
    public String getUsername () {
        return username;
    }

    @Override
    public boolean isAccountNonExpired () {
        return true;
    }

    @Override
    public boolean isAccountNonLocked () {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired () {
        return true;
    }

    /**
     * Whether the account may be used.
     * <p>
     * A suspended or deactivated account is not enabled, which is what makes Spring
     * Security refuse the credentials at sign-in. The same flag is consulted by the
     * bearer-token filter, so a token issued before the account was closed stops
     * working as soon as it is.
     */
    @Override
    public boolean isEnabled () {
        return status == null || status == UserStatus.ACTIVE;
    }

    @Override
    public boolean equals (Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }
}
