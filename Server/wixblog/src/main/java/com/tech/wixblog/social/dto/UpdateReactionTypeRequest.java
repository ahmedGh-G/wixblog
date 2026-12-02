package com.tech.wixblog.social.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record UpdateReactionTypeRequest(
        @NotBlank
        @Size(max = 50)
        String label,
        @PositiveOrZero
        Integer displayOrder
) {
}
