package ru.emobile.auth.infrastructure.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationCodeStorageService {

    private final StringRedisTemplate redisTemplate;

    private static final Duration CODE_TTL = Duration.ofMinutes(5);
    private static final String CODE_PREFIX = "code:";

    public void save(String email, String code) {
        redisTemplate.opsForValue().set(key(email), code, CODE_TTL);
        log.debug("Saved verification code for email: {}", email);
    }

    public String get(String email) {
        log.debug("Fetching verification code for email: {}", email);
        return redisTemplate.opsForValue().get(key(email));
    }

    public void delete(String email) {
        redisTemplate.delete(key(email));
        log.debug("Deleted verification code for email: {}", email);
    }

    private String key(String email) {
        return CODE_PREFIX + email;
    }
}
