package ru.emobile.notification.infrastructure.kafka.consumer;

import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.emobile.notification.domain.service.VerificationCodePrinterService;

import java.util.Map;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@EmbeddedKafka(partitions = 1, topics = "verification-codes")
@SpringBootTest(properties = {
        "app.kafka.client=spring",
        "spring.kafka.consumer.auto-offset-reset=earliest"
})
class SpringKafkaCodeConsumerTest {

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @MockitoBean
    private VerificationCodePrinterService printerService;

    @Test
    void shouldConsumeKafkaMessageAndCallService() throws Exception {
        Map<String, Object> producerProps =
                KafkaTestUtils.producerProps(embeddedKafka);

        DefaultKafkaProducerFactory<String, String> factory =
                new DefaultKafkaProducerFactory<>(producerProps,
                        new StringSerializer(),
                        new StringSerializer());

        KafkaTemplate<String, String> kafkaTemplate =
                new KafkaTemplate<>(factory);

        kafkaTemplate.setDefaultTopic("verification-codes");

        String json = """
                {
                  "email": "test@mail.com",
                  "code": "1234"
                }
                """;

        kafkaTemplate.sendDefault(json);

        Thread.sleep(1500);

        verify(printerService, times(1))
                .sendCode("test@mail.com", "1234");
    }
}
