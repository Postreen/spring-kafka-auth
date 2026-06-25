package ru.emobile.notification.infrastructure.kafka.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.emobile.notification.domain.event.VerificationCodeEvent;

import static org.junit.jupiter.api.Assertions.*;

class VerificationCodeEventMapperTest {

    private VerificationCodeEventMapper mapper;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        mapper = new VerificationCodeEventMapper(objectMapper);
    }

    @Test
    void shouldMapValidJsonToEvent() {
        String json = """
                {
                  "email": "test@mail.com",
                  "code": "1234"
                }
                """;

        VerificationCodeEvent event = mapper.fromJson(json);

        assertNotNull(event);
        assertEquals("test@mail.com", event.email());
        assertEquals("1234", event.code());
    }

    @Test
    void shouldThrowExceptionWhenJsonInvalid() {
        String invalidJson = "{ broken json }";

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> mapper.fromJson(invalidJson)
        );
        assertTrue(ex.getMessage().contains("Failed to parse Kafka message"));
    }

    @Test
    void shouldAllowMissingFieldsAsNull() {
        String json = """
            {
              "email": "test@mail.com"
            }
            """;

        VerificationCodeEvent event = mapper.fromJson(json);

        assertEquals("test@mail.com", event.email());
        assertNull(event.code());
    }
}