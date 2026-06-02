package ru.emobile.notification.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.emobile.notification.dto.VerificationCodeRequest;
import ru.emobile.notification.service.VerificationCodePrinterService;

@Component
@RequiredArgsConstructor
public class KafkaCodeConsumer {

    private final VerificationCodePrinterService printerService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "verification-codes", groupId = "notification-group")
    public void consume(String message) {
        try {
            VerificationCodeRequest event = objectMapper.readValue(message, VerificationCodeRequest.class);
            printerService.sendCode(event.email(), event.code());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
