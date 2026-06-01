package ru.emobile.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationCodeStorageService {

    private final StringRedisTemplate redis;

    private static final String PREFIX = "code:";

    public void save(String email, String code) {
        redis.opsForValue().set(PREFIX + email, code, Duration.ofMinutes(5));
    }

    public String get(String email) {
        return redis.opsForValue().get(PREFIX + email);
    }

    public void delete(String email) {
        redis.delete(PREFIX + email);
    }

}
