package ru.emobile.notification.event;

public record VerificationCodeEvent(
        String email,
        String code
) {
}
