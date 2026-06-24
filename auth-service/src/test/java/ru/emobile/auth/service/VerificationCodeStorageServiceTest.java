package ru.emobile.auth.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import ru.emobile.auth.infrastructure.redis.VerificationCodeStorageService;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationCodeStorageServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private VerificationCodeStorageService storageService;

    @Test
    void save_shouldStoreCodeWithTtl() {
        String email = "test@mail.com";
        String code = "123456";

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        storageService.save(email, code);

        verify(valueOperations).set(
                "code:" + email,
                code,
                Duration.ofMinutes(5)
        );
    }

    @Test
    void get_shouldReturnStoredCode() {
        String email = "test@mail.com";

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("code:" + email))
                .thenReturn("123456");

        String result = storageService.get(email);

        assertEquals("123456", result);
    }

    @Test
    void delete_shouldRemoveCodeFromRedis() {
        String email = "test@mail.com";

        storageService.delete(email);

        verify(redisTemplate).delete("code:" + email);
    }
}
