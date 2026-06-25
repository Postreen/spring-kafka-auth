package ru.emobile.auth.dto.kafka;

public record VerificationCodeEvent(
        String email,
        String code
) {
}
