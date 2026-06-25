package ru.emobile.auth.infrastructure.kafka.publisher;

import ru.emobile.auth.dto.kafka.VerificationCodeEvent;

public interface VerificationCodePublisher {
    void publish(VerificationCodeEvent event);
}
