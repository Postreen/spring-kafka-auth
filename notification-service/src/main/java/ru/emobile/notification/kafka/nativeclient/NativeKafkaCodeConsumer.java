package ru.emobile.notification.kafka.nativeclient;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import ru.emobile.notification.event.VerificationCodeEvent;
import ru.emobile.notification.service.VerificationCodePrinterService;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

@Slf4j
@Component
@ConditionalOnProperty(
        name = "kafka.client",
        havingValue = "native"
)
@RequiredArgsConstructor
public class NativeKafkaCodeConsumer implements SmartLifecycle {

    private final VerificationCodePrinterService printerService;
    private final ObjectMapper objectMapper;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${app.kafka-topic}")
    private String topic;

    private volatile boolean running;
    private KafkaConsumer<String, String> consumer;
    private Thread worker;

    @Override
    public void start() {

        if (running) {
            return;
        }

        running = true;

        worker = new Thread(this::pollLoop);
        worker.setName("native-kafka-consumer");
        worker.start();

        log.info("Native Kafka consumer started");
    }

    @Override
    public void stop() {

        running = false;

        if (consumer != null) {
            consumer.wakeup();
        }

        if (worker != null) {
            try {
                worker.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        log.info("Native Kafka consumer stopped");
    }

    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    private void pollLoop() {

        Properties props = new Properties();

        props.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        props.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "notification-native-group"
        );

        props.put(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest"
        );

        props.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName()
        );

        props.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName()
        );

        try (KafkaConsumer<String, String> kafkaConsumer =
                     new KafkaConsumer<>(props)) {

            this.consumer = kafkaConsumer;

            kafkaConsumer.subscribe(List.of(topic));

            while (running) {

                ConsumerRecords<String, String> records =
                        kafkaConsumer.poll(Duration.ofSeconds(1));

                for (ConsumerRecord<String, String> record : records) {

                    try {

                        VerificationCodeEvent event =
                                objectMapper.readValue(
                                        record.value(),
                                        VerificationCodeEvent.class
                                );

                        printerService.sendCode(
                                event.email(),
                                event.code()
                        );

                    } catch (IOException e) {

                        log.error(
                                "Failed to process Kafka message: {}",
                                record.value(),
                                e
                        );
                    }
                }
            }

        } catch (WakeupException ignored) {

            log.info("Kafka consumer wakeup received");

        } catch (Exception e) {

            log.error(
                    "Native Kafka consumer failed",
                    e
            );
        }
    }
}