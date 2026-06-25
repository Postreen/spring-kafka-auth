package ru.emobile.auth.infrastructure.kafka.publish;

import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;
import ru.emobile.auth.dto.kafka.VerificationCodeEvent;
import ru.emobile.auth.infrastructure.kafka.publisher.NativeKafkaVerificationCodePublisher;
import ru.emobile.auth.support.KafkaTestSupport;
import ru.emobile.auth.support.SerializerFactory;

import java.time.Duration;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@Testcontainers
class NativeKafkaVerificationCodePublisherIT {

    @Container
    static KafkaContainer kafka =
            new KafkaContainer(DockerImageName.parse("apache/kafka:4.1.1"));

    @Test
    void shouldPublishMessageToKafka() {

        var serializer = SerializerFactory.create();

        var publisher = new NativeKafkaVerificationCodePublisher(
                serializer,
                kafka.getBootstrapServers(),
                "verification-codes"
        );

        var consumer = KafkaTestSupport.createConsumer(kafka);

        publisher.publish(
                new VerificationCodeEvent("test@mail.com", "123456")
        );

        var records = consumer.poll(Duration.ofSeconds(5));

        assertThat(records.count()).isGreaterThan(0);
    }

    @Test
    void shouldCloseProducerWithoutErrors() {

        var serializer = SerializerFactory.create();

        var publisher = new NativeKafkaVerificationCodePublisher(
                serializer,
                kafka.getBootstrapServers(),
                "verification-codes"
        );

        publisher.close();

        assertThat(true).isTrue();
    }
}