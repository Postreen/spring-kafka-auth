package ru.emobile.notification.infrastructure.kafka.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.emobile.notification.domain.event.VerificationCodeEvent;

@Component
@RequiredArgsConstructor
public class VerificationCodeEventMapper {

    private final ObjectMapper objectMapper;

    public VerificationCodeEvent fromJson(String json) {
        try {
            return objectMapper.readValue(json, VerificationCodeEvent.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse Kafka message: " + json, e);
        }
    }
}
