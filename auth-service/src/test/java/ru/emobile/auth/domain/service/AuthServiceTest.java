package ru.emobile.auth.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.emobile.auth.domain.generator.VerificationCodeGenerator;
import ru.emobile.auth.domain.service.AuthService;
import ru.emobile.auth.dto.kafka.VerificationCodeEvent;
import ru.emobile.auth.exception.CodeNotFoundException;
import ru.emobile.auth.exception.InvalidCodeException;
import ru.emobile.auth.infrastructure.kafka.publisher.VerificationCodePublisher;
import ru.emobile.auth.infrastructure.redis.VerificationCodeStorageService;
import ru.emobile.auth.infrastructure.security.JwtService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private VerificationCodeStorageService storage;

    @Mock
    private VerificationCodeGenerator generator;

    @Mock
    private VerificationCodePublisher publisher;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Должен сохранить сгенерированный код и отправить событие в Kafka")
    void shouldGenerateCode_saveAndPublishEvent() {
        String email = "test@mail.com";
        when(generator.generate()).thenReturn("123456");

        authService.generateCode(email);

        verify(storage).save(email, "123456");

        ArgumentCaptor<VerificationCodeEvent> eventCaptor = ArgumentCaptor.forClass(VerificationCodeEvent.class);
        verify(publisher).publish(eventCaptor.capture());

        assertEquals(email, eventCaptor.getValue().email());
        assertEquals("123456", eventCaptor.getValue().code());
    }

    @Test
    @DisplayName("Должен выбросить исключение, если код подтверждения отсутствует в хранилище")
    void shouldThrowException_whenCodeMissing() {
        String email = "missing@mail.com";
        when(storage.get(email)).thenReturn(null);

        assertThrows(CodeNotFoundException.class,
                () -> authService.verifyCodeAndGetToken(email, "123456"));

        verify(storage, never()).delete(email);
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    @DisplayName("Должен выбросить исключение, если передан неверный код подтверждения")
    void shouldThrowException_whenCodeInvalid() {
        String email = "test@mail.com";
        when(storage.get(email)).thenReturn("654321");

        assertThrows(InvalidCodeException.class,
                () -> authService.verifyCodeAndGetToken(email, "123456"));

        verify(storage, never()).delete(any());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    @DisplayName("Должен удалить код из хранилища и вернуть JWT при успешной проверке кода")
    void shouldReturnJwt_whenCodeIsValid() {
        String email = "test@mail.com";
        when(storage.get(email)).thenReturn("123456");
        when(jwtService.generateToken(email)).thenReturn("jwt-token");

        String token = authService.verifyCodeAndGetToken(email, "123456");

        assertEquals("jwt-token", token);

        verify(storage).delete(email);
        verify(jwtService).generateToken(email);
    }
}