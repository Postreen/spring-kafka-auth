package ru.emobile.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.emobile.auth.domain.service.AuthService;
import ru.emobile.auth.dto.api.EmailRequest;
import ru.emobile.auth.dto.api.VerificationCodeRequest;
import ru.emobile.auth.exception.CodeNotFoundException;
import ru.emobile.auth.exception.InvalidCodeException;
import ru.emobile.auth.infrastructure.security.JwtService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @DisplayName("Должен вернуть HTTP 200 и запросить код подтверждения для корректного email")
    void requestCode_shouldReturnOk_whenEmailIsValid() throws Exception {
        var request = new EmailRequest("test@mail.com");

        mockMvc.perform(post("/auth/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Code requested, check logs."));

        verify(authService).generateCode("test@mail.com");
    }

    @Test
    @DisplayName("Должен вернуть JWT-токен при успешной проверке кода подтверждения")
    void verify_shouldReturnToken_whenCodeIsValid() throws Exception {
        var request = new VerificationCodeRequest("test@mail.com", "123456");
        when(authService.verifyCodeAndGetToken("test@mail.com", "123456"))
                .thenReturn("jwt-token");

        mockMvc.perform(post("/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt-token"));

        verify(authService).verifyCodeAndGetToken("test@mail.com", "123456");
    }

    @Test
    @DisplayName("Должен вернуть HTTP 404, если код подтверждения для email не найден")
    void verify_shouldReturnNotFound_whenCodeDoesNotExist() throws Exception {
        var request = new VerificationCodeRequest("missing@mail.com", "123456");
        when(authService.verifyCodeAndGetToken(request.email(), request.code()))
                .thenThrow(new CodeNotFoundException(request.email()));

        mockMvc.perform(post("/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CODE_NOT_FOUND"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Должен вернуть HTTP 409, если передан неверный код подтверждения")
    void verify_shouldReturnConflict_whenCodeIsInvalid() throws Exception {
        var request = new VerificationCodeRequest("test@mail.com", "000000");
        when(authService.verifyCodeAndGetToken(request.email(), request.code()))
                .thenThrow(new InvalidCodeException(request.email()));

        mockMvc.perform(post("/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_CODE"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Должен вернуть HTTP 400 при запросе кода подтверждения с некорректным email")
    void requestCode_shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {
        var request = new EmailRequest("bad-email");

        mockMvc.perform(post("/auth/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.details.email").exists());
    }

    @Test
    @DisplayName("Должен вернуть тестовое сообщение при обращении к защищенному эндпоинту")
    void shouldReturnTestMessage_whenCallingTestEndpoint() throws Exception {
        mockMvc.perform(get("/auth/test"))
                .andExpect(status().isOk())
                .andExpect(content().string("Secure. Hello "));
    }

    @Test
    @DisplayName("Должен вернуть HTTP 400 при передаче некорректного email")
    void verify_shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {
        var request = new VerificationCodeRequest(
                "bad-email",
                "123456"
        );

        mockMvc.perform(post("/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("Должен вернуть HTTP 400 при передаче пустого кода подтверждения")
    void verify_shouldReturnBadRequest_whenCodeIsBlank() throws Exception {
        var request = new VerificationCodeRequest(
                "test@mail.com",
                ""
        );

        mockMvc.perform(post("/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.details.code").exists());

        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("Должен вернуть HTTP 400 при передаче пустого тела запроса на получение кода")
    void requestCode_shouldReturnBadRequest_whenRequestBodyIsEmpty() throws Exception {
        mockMvc.perform(post("/auth/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }
}