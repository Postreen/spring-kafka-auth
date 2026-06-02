package ru.emobile.auth.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.emobile.auth.dto.VerificationCodeRequest;

@Component
@RequiredArgsConstructor
public class KafkaCodeProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String topic = "verification-codes";

    public void sendCode(String email, String code) {
        VerificationCodeRequest message = new VerificationCodeRequest(email, code);
        try {
            String json = objectMapper.writeValueAsString(message);
            kafkaTemplate.send(topic, email, json);
            System.out.println("Sent JSON code to Kafka: " + json);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }
}
