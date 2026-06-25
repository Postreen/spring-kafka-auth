package ru.emobile.notification.infrastructure.kafka.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.junit.jupiter.api.Test;
import ru.emobile.notification.application.processor.VerificationCodeEventProcessor;
import ru.emobile.notification.infrastructure.kafka.factory.KafkaConsumerFactory;

import java.time.Duration;
import java.util.Collections;

import static org.mockito.Mockito.*;

class NativeKafkaCodeConsumerTest {

    @Test
    void shouldPollMessageAndProcessIt() throws Exception {
        KafkaConsumerFactory factory = mock(KafkaConsumerFactory.class);
        VerificationCodeEventProcessor processor = mock(VerificationCodeEventProcessor.class);

        KafkaConsumer<String, String> consumer = mock(KafkaConsumer.class);

        when(factory.create(any(), any(), any(), any()))
                .thenReturn(consumer);

        ConsumerRecord<String, String> record =
                new ConsumerRecord<>("topic", 0, 0L, "key", "{\"email\":\"a@b.com\",\"code\":\"1234\"}");

        ConsumerRecords<String, String> records =
                new ConsumerRecords<>(Collections.singletonMap(
                        new org.apache.kafka.common.TopicPartition("topic", 0),
                        Collections.singletonList(record)
                ));

        when(consumer.poll(any(Duration.class)))
                .thenReturn(records)
                .thenReturn(ConsumerRecords.empty());

        NativeKafkaCodeConsumer consumerService =
                new NativeKafkaCodeConsumer(factory, processor);

        inject(consumerService, "bootstrapServers", "localhost:9092");
        inject(consumerService, "groupId", "group");
        inject(consumerService, "autoOffsetReset", "earliest");
        inject(consumerService, "topic", "topic");

        consumerService.start();

        Thread.sleep(500);

        consumerService.stop();

        verify(factory, times(1))
                .create(any(), any(), any(), any());

        verify(processor, times(1))
                .process("{\"email\":\"a@b.com\",\"code\":\"1234\"}");

        verify(consumer, atLeastOnce()).poll(any(Duration.class));
    }

    private void inject(Object target, String field, Object value) throws Exception {
        var f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.set(target, value);
    }
}
