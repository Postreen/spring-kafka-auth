package ru.emobile.auth.exception;

public class KafkaSendException extends RuntimeException {

    public KafkaSendException(Throwable cause) {
        super("Failed to send message to Kafka", cause);
    }
}
