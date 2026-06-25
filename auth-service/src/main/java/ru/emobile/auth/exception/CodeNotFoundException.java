package ru.emobile.auth.exception;

public class CodeNotFoundException extends RuntimeException {
    public CodeNotFoundException(String email) {
        super("Code not found or expired for " + email);
    }
}

