package ru.emobile.notification.domain.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class VerificationCodePrinterService {

    public void sendCode(String email, String code) {
        log.info("Verification code for {}: {}", email, code);
    }
}
