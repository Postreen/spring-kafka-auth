package ru.emobile.auth.infrastructure.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.emobile.auth.infrastructure.security.JwtService;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            Base64.getEncoder().encodeToString(
                    "0123456789abcdef0123456789abcdef"
                            .getBytes(StandardCharsets.UTF_8)
            );

    @Test
    @DisplayName("Сгенерировать валидный токен")
    void shouldGenerateValidToken() {
        JwtService jwtService = new JwtService(SECRET, 60_000);

        String token = jwtService.generateToken("test@mail.com");

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @DisplayName("Извлечь email из токена")
    void shouldExtractEmailFromToken() {
        JwtService jwtService = new JwtService(SECRET, 60_000);

        String token = jwtService.generateToken("test@mail.com");

        assertEquals("test@mail.com", jwtService.extractEmail(token));
    }

    @Test
    @DisplayName("Вернуть true для валидного токена")
    void shouldReturnTrueForValidToken() {
        JwtService jwtService = new JwtService(SECRET, 60_000);

        String token = jwtService.generateToken("test@mail.com");

        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    @DisplayName("Вернуть false для некорректного токена")
    void shouldReturnFalseForInvalidToken() {
        JwtService jwtService = new JwtService(SECRET, 60_000);

        assertFalse(jwtService.isTokenValid("invalid-token"));
    }

    @Test
    @DisplayName("Вернуть false для истекшего токена")
    void shouldReturnFalseForExpiredToken() {
        JwtService jwtService = new JwtService(SECRET, -1);

        String token = jwtService.generateToken("test@mail.com");

        assertFalse(jwtService.isTokenValid(token));
    }
}