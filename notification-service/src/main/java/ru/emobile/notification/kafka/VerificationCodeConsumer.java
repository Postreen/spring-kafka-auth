package ru.emobile.notification.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class VerificationCodeConsumer {

    @KafkaListener(topics = "verification-codes", groupId = "notification-group")
    public void listen(String message) {
        System.out.println("Received code from Kafka: " + message);
    }
}
