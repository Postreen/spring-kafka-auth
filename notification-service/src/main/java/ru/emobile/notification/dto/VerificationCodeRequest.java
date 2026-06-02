package ru.emobile.notification.dto;

public record VerificationCodeRequest(
        String email,
        String code
) {
}
