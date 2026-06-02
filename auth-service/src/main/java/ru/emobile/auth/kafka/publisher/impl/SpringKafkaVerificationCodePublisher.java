package ru.emobile.auth.kafka.publisher.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.emobile.auth.dto.kafka.VerificationCodeEvent;
import ru.emobile.auth.kafka.publisher.VerificationCodePublisher;
import ru.emobile.auth.kafka.publisher.impl.mapper.VerificationCodeEventSerializer;

@Slf4j
@Component
@ConditionalOnProperty(
        name = "app.kafka.client",
        havingValue = "spring",
        matchIfMissing = true
)
@RequiredArgsConstructor
public class SpringKafkaVerificationCodePublisher
        implements VerificationCodePublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final VerificationCodeEventSerializer serializer;

    @Value("${app.kafka.topic}")
    private String topic;

    @Override
    public void publish(
            VerificationCodeEvent event
    ) {

        kafkaTemplate.send(
                topic,
                event.email(),
                serializer.serialize(event)
        );
    }
}
