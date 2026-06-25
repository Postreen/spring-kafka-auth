package ru.emobile.auth.domain.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.emobile.auth.domain.generator.VerificationCodeGenerator;
import ru.emobile.auth.dto.kafka.VerificationCodeEvent;
import ru.emobile.auth.exception.CodeNotFoundException;
import ru.emobile.auth.exception.InvalidCodeException;
import ru.emobile.auth.infrastructure.kafka.publisher.VerificationCodePublisher;
import ru.emobile.auth.infrastructure.redis.VerificationCodeStorageService;
import ru.emobile.auth.infrastructure.security.JwtService;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final VerificationCodeStorageService storage;
    private final VerificationCodeGenerator generator;
    private final VerificationCodePublisher publisher;
    private final JwtService jwtService;

    public void generateCode(String email) {
        String code = generator.generate();
        publisher.publish(
                new VerificationCodeEvent(
                        email,
                        code
                )
        );
        log.info("Generated verification code for email: {}", email);
        storage.save(email, code);
    }

    public String verifyCodeAndGetToken(
            String email,
            String code
    ) {
        log.info("Verifying code for email: {}", email);
        String storedCode = storage.get(email);
        if (storedCode == null) {
            log.warn("Verification failed: code not found for email {}", email);
            throw new CodeNotFoundException(email);
        }

        if (!storedCode.equals(code)) {
            log.warn("Verification failed: invalid code for email {}", email);
            throw new InvalidCodeException(email);
        }

        storage.delete(email);
        log.info("Verification succeeded for email: {}", email);

        return jwtService.generateToken(email);
    }
}