package com.tech.wixblog.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectTagSuggestionRequest(@NotBlank @Size(max = 500) String feedback) {
}
