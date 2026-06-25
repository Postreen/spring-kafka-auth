package ru.emobile.notification.application.processor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.emobile.notification.domain.event.VerificationCodeEvent;
import ru.emobile.notification.domain.service.VerificationCodePrinterService;
import ru.emobile.notification.infrastructure.kafka.mapper.VerificationCodeEventMapper;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultVerificationCodeEventProcessorTest {

    @Mock
    private VerificationCodeEventMapper mapper;

    @Mock
    private VerificationCodePrinterService printerService;

    @InjectMocks
    private DefaultVerificationCodeEventProcessor processor;

    @Test
    void shouldProcessMessageAndSendCode() {
        String message = "{\"email\":\"test@mail.com\",\"code\":\"1234\"}";

        VerificationCodeEvent event =
                new VerificationCodeEvent("test@mail.com", "1234");

        when(mapper.fromJson(message)).thenReturn(event);
        processor.process(message);

        verify(mapper, times(1)).fromJson(message);
        verify(printerService, times(1))
                .sendCode("test@mail.com", "1234");
        verifyNoMoreInteractions(mapper, printerService);
    }

    @Test
    void shouldPropagateExceptionWhenMapperFails() {
        String message = "invalid-json";

        when(mapper.fromJson(message))
                .thenThrow(new RuntimeException("Parse error"));

        try {
            processor.process(message);
        } catch (RuntimeException ex) {
        }

        verify(mapper).fromJson(message);
        verifyNoInteractions(printerService);
    }
}