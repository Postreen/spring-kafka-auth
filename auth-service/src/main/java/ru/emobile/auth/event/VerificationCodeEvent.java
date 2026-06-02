package ru.emobile.auth.event;

public record VerificationCodeEvent(
        String email,
        String code
) {
}
