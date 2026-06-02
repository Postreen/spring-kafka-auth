package ru.emobile.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.emobile.auth.exception.CodeNotFoundException;
import ru.emobile.auth.exception.InvalidCodeException;
import ru.emobile.auth.kafka.KafkaCodeProducer;
import ru.emobile.auth.service.generator.VerificationCodeGenerator;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final KafkaCodeProducer kafkaProducer;
    private final VerificationCodeStorageService verificationCodeStorageService;
    private final VerificationCodeGenerator generator;

    public void generateCode(String email) {
        String code = generator.generate();
        kafkaProducer.sendCode(email, code);
        verificationCodeStorageService.save(email, code);
    }

    public void verifyCode(String email, String code) {
        String storedCode = verificationCodeStorageService.get(email);

        if (storedCode == null) {
            throw new CodeNotFoundException(email);
        }

        if (!storedCode.equals(code)) {
            throw new InvalidCodeException(email);
        }

        verificationCodeStorageService.delete(email);
    }
}