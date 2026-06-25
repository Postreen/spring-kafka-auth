package ru.emobile.notification.infrastructure.kafka.factory;

import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class KafkaConsumerFactoryTest {

    @Test
    void shouldCreateConsumerWithCorrectConfiguration() {

        KafkaConsumerFactory factory = new KafkaConsumerFactory();

        String bootstrapServers = "localhost:9092";
        String groupId = "test-group";
        String autoOffsetReset = "earliest";
        String topic = "test-topic";

        KafkaConsumer<String, String> consumer =
                factory.create(bootstrapServers, groupId, autoOffsetReset, topic);

        assertNotNull(consumer);
        assertDoesNotThrow(consumer::subscription);
        assertTrue(consumer.subscription().contains(topic));
        consumer.close();
    }
}
