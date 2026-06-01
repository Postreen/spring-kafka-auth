package ru.emobile.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.emobile.auth.kafka.KafkaCodeProducer;
import ru.emobile.auth.service.generator.VerificationCodeGenerator;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final KafkaCodeProducer kafkaProducer;
    private final VerificationCodeStorageService verificationCodeStorageService;
    private final VerificationCodeGenerator generator;

    public String generateCode(String email) {
        String code = generator.generate();
        verificationCodeStorageService.save(email, code);
        kafkaProducer.sendCode(email, code);
        return code;
    }

    public boolean verifyCode(String email, String code) {
        String storedCode = verificationCodeStorageService.get(email);
        if (storedCode == null || !storedCode.equals(code)) return false;
        verificationCodeStorageService.delete(email);
        return true;
    }
}