package ru.emobile.auth.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.emobile.auth.infrastructure.kafka.mapper.VerificationCodeEventSerializer;

public class SerializerFactory {

    public static VerificationCodeEventSerializer create() {
        return new VerificationCodeEventSerializer(new ObjectMapper());
    }
}
