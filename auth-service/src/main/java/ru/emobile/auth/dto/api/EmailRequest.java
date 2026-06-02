package ru.emobile.auth.dto.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailRequest(
        @Email
        @NotBlank
        String email
) {
}
