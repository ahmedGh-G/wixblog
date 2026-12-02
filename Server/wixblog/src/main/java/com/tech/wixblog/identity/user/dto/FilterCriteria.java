package com.tech.wixblog.identity.user.dto;

import java.time.LocalDate;
import java.util.Set;

public record FilterCriteria(String userName, String firstName, String lastName, String email,
                             String bio, LocalDate dateOfBirth,
                             Set<String> roles, LocalDate createdFrom,
                             LocalDate createdTo) {
}
