package ru.emobile.notification.service;

import org.springframework.stereotype.Service;

@Service
public class VerificationCodePrinterService {

    public void sendCode(String email, String code) {
        System.out.printf(
                "Verification code for %s: %s%n",
                email,
                code
        );
    }
}
