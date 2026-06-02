package ru.emobile.auth.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.emobile.auth.event.VerificationCodeEvent;
import ru.emobile.auth.exception.KafkaSendException;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaCodeProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    @Value("${app.kafka-topic}")
    private String topic;

    public void sendCode(String email, String code) {
        try {
            VerificationCodeEvent event = new VerificationCodeEvent(email, code);
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, email, json);
            log.info("Code sent to kafka for {}", email);
        } catch (Exception e) {
            log.error(
                    "Failed to send verification code for {}",
                    email,
                    e
            );
            throw new KafkaSendException(e);
        }
    }
}
