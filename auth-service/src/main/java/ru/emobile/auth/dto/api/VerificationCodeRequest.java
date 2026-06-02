package ru.emobile.auth.dto.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VerificationCodeRequest(
        @Email
        @NotBlank
        String email,

        @NotBlank
        String code
) {
}
