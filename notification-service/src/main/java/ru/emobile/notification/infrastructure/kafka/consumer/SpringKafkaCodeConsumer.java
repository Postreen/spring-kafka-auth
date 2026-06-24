package ru.emobile.notification.infrastructure.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.emobile.notification.domain.event.VerificationCodeEvent;
import ru.emobile.notification.domain.service.VerificationCodePrinterService;

import java.io.IOException;

@Slf4j
@Component
@ConditionalOnProperty(
        name = "app.kafka.client",
        havingValue = "spring",
        matchIfMissing = true
)
@RequiredArgsConstructor
public class SpringKafkaCodeConsumer {

    private final VerificationCodePrinterService printerService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${app.kafka.topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String message) {
        try {
            VerificationCodeEvent event = objectMapper.readValue(
                    message,
                    VerificationCodeEvent.class
            );
            printerService.sendCode(event.email(), event.code());
        } catch (IOException e) {
            log.error("Failed to process kafka message: {}", message, e);
        }
    }
}