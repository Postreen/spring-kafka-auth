package ru.emobile.auth.service.generator;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class VerificationCodeGenerator {

    private final SecureRandom random = new SecureRandom();

    public String generate() {
        return String.format("%06d",
                random.nextInt(900000) + 100000);
    }
}
