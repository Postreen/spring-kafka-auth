package ru.emobile.notification.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import ru.emobile.notification.dto.VerificationCodeRequest;
import ru.emobile.notification.service.VerificationCodePrinterService;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

public class KafkaConsumerNative {

    public static void main(String[] args) {

        VerificationCodePrinterService printerService = new VerificationCodePrinterService();
        ObjectMapper objectMapper = new ObjectMapper();

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "notification-native-group");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {

            consumer.subscribe(List.of("verification-codes"));
            System.out.println("Native Kafka consumer started. Listening to topic: verification-codes");

            while (true) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
                for (ConsumerRecord<String, String> record : records) {
                    try {
                        VerificationCodeRequest message = objectMapper.readValue(
                                record.value(),
                                VerificationCodeRequest.class
                        );
                        printerService.sendCode(message.email(), message.code());
                    } catch (Exception e) {
                        System.err.println("Failed to parse message: " + record.value());
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}