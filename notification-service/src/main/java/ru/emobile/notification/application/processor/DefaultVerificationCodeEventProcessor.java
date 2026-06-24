package ru.emobile.notification.application.processor;

import lombok.RequiredArgsConstructor;
import ru.emobile.notification.domain.event.VerificationCodeEvent;
import ru.emobile.notification.infrastructure.kafka.mapper.VerificationCodeEventMapper;
import ru.emobile.notification.domain.service.VerificationCodePrinterService;

@RequiredArgsConstructor
public class DefaultVerificationCodeEventProcessor implements VerificationCodeEventProcessor {

    private final VerificationCodeEventMapper mapper;
    private final VerificationCodePrinterService printerService;

    @Override
    public void process(String message) {
        VerificationCodeEvent event = mapper.fromJson(message);
        printerService.sendCode(event.email(), event.code());
    }
}
