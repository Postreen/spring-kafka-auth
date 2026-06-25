package ru.emobile.auth.infrastructure.kafka.publish;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import ru.emobile.auth.dto.kafka.VerificationCodeEvent;
import ru.emobile.auth.infrastructure.kafka.mapper.VerificationCodeEventSerializer;
import ru.emobile.auth.infrastructure.kafka.publisher.SpringKafkaVerificationCodePublisher;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpringKafkaVerificationCodePublisherTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private VerificationCodeEventSerializer serializer;

    @InjectMocks
    private SpringKafkaVerificationCodePublisher publisher;

    @Test
    void shouldSendEventToKafka() {
        VerificationCodeEvent event =
                new VerificationCodeEvent("test@mail.com", "123456");

        when(serializer.serialize(event)).thenReturn("{json}");

        ReflectionTestUtils.setField(
                publisher,
                "topic",
                "verification-codes"
        );

        publisher.publish(event);

        verify(kafkaTemplate).send(
                "verification-codes",
                "test@mail.com",
                "{json}"
        );
    }
}
