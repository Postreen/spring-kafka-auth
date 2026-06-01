package ru.emobile.auth.dto;

public record VerifyCodeRequest (
        String email,
        String code
){
}
