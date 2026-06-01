package ru.emobile.auth.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaCodeProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic = "verification-codes";

    public void sendCode(String email, String code) {
        String message = email + ":" + code;
        kafkaTemplate.send(topic, email, message);
        System.out.println("Sent code to Kafka: " + message);
    }
}
