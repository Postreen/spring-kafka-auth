package ru.emobile.notification.kafka.nativeclient;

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
import ru.emobile.notification.kafka.nativeclient.mapper.VerificationCodeEventMapper;
import ru.emobile.notification.service.VerificationCodePrinterService;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

@Slf4j
@Component
@ConditionalOnProperty(
        name = "app.kafka.client",
        havingValue = "native"
)
@RequiredArgsConstructor
public class NativeKafkaCodeConsumer implements SmartLifecycle {

    private final VerificationCodePrinterService printerService;
    private final VerificationCodeEventMapper mapper;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    @Value("${spring.kafka.consumer.auto-offset-reset}")
    private String autoOffsetReset;

    @Value("${app.kafka.topic}")
    private String topic;

    private volatile boolean running;
    private volatile KafkaConsumer<String, String> consumer;
    private Thread worker;

    @Override
    public void start() {
        if (running) return;
        running = true;

        worker = new Thread(this::pollLoop);
        worker.setName("native-kafka-consumer");
        worker.start();

        log.info("Native Kafka consumer starting...");
    }

    @Override
    public void stop() {
        running = false;
        if (consumer != null) consumer.wakeup();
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
    public void stop(Runnable callback) { stop(); callback.run(); }

    @Override
    public boolean isRunning() { return running; }

    @Override
    public boolean isAutoStartup() { return true; }

    private void pollLoop() {
        try (KafkaConsumer<String, String> kafkaConsumer = createConsumer()) {
            this.consumer = kafkaConsumer;
            log.info("Native Kafka consumer started on topic {}", topic);

            while (running) {
                ConsumerRecords<String, String> records = kafkaConsumer.poll(Duration.ofSeconds(1));
                for (ConsumerRecord<String, String> record : records) {
                    processRecord(record);
                }
            }

        } catch (WakeupException ignored) {
            log.info("Kafka consumer wakeup received");
        } catch (Exception e) {
            log.error("Native Kafka consumer failed", e);
        }
    }

    private KafkaConsumer<String, String> createConsumer() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> kafkaConsumer = new KafkaConsumer<>(props);
        kafkaConsumer.subscribe(List.of(topic));
        return kafkaConsumer;
    }

    private void processRecord(ConsumerRecord<String, String> record) {
        VerificationCodeEvent event = mapper.fromJson(record.value());
        printerService.sendCode(event.email(), event.code());
    }
}