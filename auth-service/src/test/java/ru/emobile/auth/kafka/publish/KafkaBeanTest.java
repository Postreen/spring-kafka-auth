package ru.emobile.auth.kafka.publish;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import ru.emobile.auth.AuthServiceApplication;
import ru.emobile.auth.kafka.publisher.VerificationCodePublisher;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(properties = "app.kafka.client=native")
class KafkaBeanTest {

    @ParameterizedTest
    @ValueSource(strings = {"spring", "native"})
    @DisplayName("Должен загружаться корректный Kafka Publisher в зависимости от app.kafka.client")
    void shouldLoadPublisher(String mode) {

        try (var context = new SpringApplicationBuilder(AuthServiceApplication.class)
                .properties("app.kafka.client=" + mode)
                .run()) {

            VerificationCodePublisher publisher =
                    context.getBean(VerificationCodePublisher.class);

            assertThat(publisher).isNotNull();
        }
    }
}
