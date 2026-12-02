package com.tech.wixblog.social.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateCommentRequest(
        @NotBlank
        @Size(max = 5000)
        String content,
        UUID parentCommentId
) {
}