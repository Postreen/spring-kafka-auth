package ru.emobile.notification.domain.event;

public record VerificationCodeEvent(
        String email,
        String code
) {
}
