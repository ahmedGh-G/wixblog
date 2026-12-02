package com.tech.wixblog.content.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record ScheduleStoryRequest(@NotNull Instant publishAt) {
}
