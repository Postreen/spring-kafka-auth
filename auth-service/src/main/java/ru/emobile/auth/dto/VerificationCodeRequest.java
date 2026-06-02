package ru.emobile.auth.dto;

public record VerificationCodeRequest(
        String email,
        String code
){
}
