package com.tech.wixblog.identity.auth.dto;

import java.util.List;

public record JwtResponse(
        String token,
        String refreshToken,
        String type,
        Long id,
        String username,
        String email,
        List<String> roles
) {
    public JwtResponse (String token, String refreshToken, Long id, String username, String email,
                        List<String> roles) {
        this(token, refreshToken, "Bearer", id, username, email, roles);
    }

    public static JwtResponse to (String token,
                                  String refreshToken,
                                  Long id,
                                  String username,
                                  String email,
                                  List<String> roles) {
        return new JwtResponse(token, refreshToken, "Bearer", id, username, email, roles);
    }
}
