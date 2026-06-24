package ru.emobile.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ru.emobile.auth.dto.api.EmailRequest;
import ru.emobile.auth.dto.api.VerificationCodeRequest;
import ru.emobile.auth.support.TestcontainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {
        "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "jwt.expiration-ms=600000",
        "app.kafka.client=spring",
        "app.kafka.topics=verification-codes"
})
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @BeforeEach
    void cleanRedis() {
        var connection = redisTemplate.getConnectionFactory().getConnection();
        connection.flushAll();
        connection.close();
    }

    @Test
    void shouldGenerateCode_saveToRedis() throws Exception {

        String email = "test@mail.com";

        mockMvc.perform(post("/auth/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EmailRequest(email)
                        )))
                .andExpect(status().isOk());

        String code =
                redisTemplate.opsForValue().get("code:" + email);

        assertThat(code).isNotNull();
    }

    @Test
    void shouldReturnJwt_andDeleteCode_whenVerificationIsSuccessful()
            throws Exception {

        String email = "test@mail.com";

        mockMvc.perform(post("/auth/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EmailRequest(email)
                        )))
                .andExpect(status().isOk());

        String code =
                redisTemplate.opsForValue().get("code:" + email);

        assertThat(code).isNotNull();

        mockMvc.perform(post("/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new VerificationCodeRequest(
                                        email,
                                        code
                                )
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());

        assertThat(
                redisTemplate.opsForValue().get("code:" + email)
        ).isNull();
    }

    @Test
    void shouldReturn409_whenCodeIsInvalid() throws Exception {
        String email = "test@mail.com";

        mockMvc.perform(post("/auth/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new EmailRequest(email))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new VerificationCodeRequest(email, "999999")
                        )))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn404_whenCodeNotFound() throws Exception {
        mockMvc.perform(post("/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new VerificationCodeRequest("unknown@mail.com", "123456")
                        )))
                .andExpect(status().isNotFound());
    }
}