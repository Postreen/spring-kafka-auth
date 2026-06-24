package ru.emobile.auth.infrastructure.kafka.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.emobile.auth.dto.kafka.VerificationCodeEvent;
import ru.emobile.auth.exception.KafkaSendException;

@Component
@RequiredArgsConstructor
public class VerificationCodeEventSerializer {
    private final ObjectMapper objectMapper;

    public String serialize(
            VerificationCodeEvent event
    ) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new KafkaSendException(e);
        }
    }
}
