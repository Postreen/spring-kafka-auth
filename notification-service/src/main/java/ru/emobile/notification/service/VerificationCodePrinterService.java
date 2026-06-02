package ru.emobile.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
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
