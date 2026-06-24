package ru.emobile.notification.infrastructure.kafka.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import ru.emobile.notification.application.processor.VerificationCodeEventProcessor;
import ru.emobile.notification.infrastructure.kafka.factory.KafkaConsumerFactory;

import java.time.Duration;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.kafka.client", havingValue = "native")
public class NativeKafkaCodeConsumer implements SmartLifecycle {

    private final KafkaConsumerFactory factory;
    private final VerificationCodeEventProcessor processor;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    @Value("${spring.kafka.consumer.auto-offset-reset}")
    private String autoOffsetReset;

    @Value("${app.kafka.topic}")
    private String topic;

    private volatile boolean running;
    private KafkaConsumer<String, String> consumer;
    private Thread worker;

    public NativeKafkaCodeConsumer(
            KafkaConsumerFactory factory,
            VerificationCodeEventProcessor processor
    ) {
        this.factory = factory;
        this.processor = processor;
    }

    @Override
    public void start() {
        if (running) return;

        running = true;

        worker = new Thread(this::loop);
        worker.setName("native-kafka-consumer");
        worker.start();

        log.info("Kafka consumer started");
    }

    private void loop() {
        try (KafkaConsumer<String, String> c =
                     factory.create(bootstrapServers, groupId, autoOffsetReset, topic)) {

            this.consumer = c;

            while (running) {
                var records = c.poll(Duration.ofSeconds(1));

                for (var r : records) {
                    processor.process(r.value());
                }
            }

        } catch (WakeupException ignored) {
            log.info("Consumer wakeup");
        } catch (Exception e) {
            log.error("Consumer failed", e);
        }
    }

    @Override
    public void stop() {
        running = false;
        if (consumer != null) consumer.wakeup();
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}