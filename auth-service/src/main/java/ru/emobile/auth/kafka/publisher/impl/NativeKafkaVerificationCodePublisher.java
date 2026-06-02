package ru.emobile.auth.kafka.publisher.impl;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import ru.emobile.auth.dto.kafka.VerificationCodeEvent;
import ru.emobile.auth.exception.KafkaSendException;
import ru.emobile.auth.kafka.publisher.VerificationCodePublisher;
import ru.emobile.auth.kafka.publisher.impl.mapper.VerificationCodeEventSerializer;

import java.util.Properties;

@Slf4j
@Component
@ConditionalOnProperty(
        name = "app.kafka.client",
        havingValue = "native"
)
public class NativeKafkaVerificationCodePublisher
        implements VerificationCodePublisher {

    private final VerificationCodeEventSerializer serializer;
    private final Properties producerProperties;
    private final String topic;

    private volatile KafkaProducer<String, String> producer;

    public NativeKafkaVerificationCodePublisher(
            VerificationCodeEventSerializer serializer,
            @Value("${spring.kafka.bootstrap-servers}")
            String bootstrapServers,
            @Value("${app.kafka.topic}")
            String topic
    ) {
        this.serializer = serializer;
        this.topic = topic;
        this.producerProperties = new Properties();
        this.producerProperties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        this.producerProperties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        this.producerProperties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
    }

    @Override
    public void publish(VerificationCodeEvent event) {
        try {
            producer().send(
                    new ProducerRecord<>(
                            topic,
                            event.email(),
                            serializer.serialize(event)
                    )
            );
            log.info("Verification code event sent to Kafka for {}", event.email());
        } catch (Exception e) {
            log.error("Failed to send Kafka message for {}", event.email(), e);
            throw new KafkaSendException(e);
        }
    }

    private KafkaProducer<String, String> producer() {
        KafkaProducer<String, String> current = producer;
        if (current != null) {
            return current;
        }
        synchronized (this) {
            if (producer == null) {
                producer = new KafkaProducer<>(
                        producerProperties
                );
            }
            return producer;
        }
    }

    @PreDestroy
    public void close() {
        KafkaProducer<String, String> current = producer;
        if (current != null) {
            current.flush();
            current.close();
            log.info("Native Kafka producer closed");
        }
    }
}