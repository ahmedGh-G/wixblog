package com.tech.wixblog.identity.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record TokenRefreshRequest
        (@NotBlank String refreshToken) {
}

