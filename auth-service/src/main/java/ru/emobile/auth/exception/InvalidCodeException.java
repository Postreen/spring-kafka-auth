package ru.emobile.auth.exception;

public class InvalidCodeException extends RuntimeException {
    public InvalidCodeException(String email) {
        super("Invalid code for " + email);
    }
}

