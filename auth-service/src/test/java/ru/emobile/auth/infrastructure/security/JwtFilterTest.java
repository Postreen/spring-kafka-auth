package ru.emobile.auth.infrastructure.security;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.emobile.auth.infrastructure.security.JwtFilter;
import ru.emobile.auth.infrastructure.security.JwtService;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtFilter jwtFilter;

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Продолжить цепочку фильтров, если заголовок Authorization отсутствует")
    void shouldPassRequestWhenAuthorizationHeaderMissing() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    @DisplayName("Аутентифицировать пользователя, если токен валидный")
    void shouldAuthenticateWhenTokenIsValid() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        var response = new MockHttpServletResponse();

        when(jwtService.isTokenValid("valid-token")).thenReturn(true);
        when(jwtService.extractEmail("valid-token")).thenReturn("test@mail.com");

        jwtFilter.doFilter(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        Assertions.assertEquals("test@mail.com", SecurityContextHolder.getContext().getAuthentication().getName());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Вернуть 403 Forbidden, если токен невалидный")
    void shouldReturn403WhenTokenIsInvalid() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");
        var response = new MockHttpServletResponse();

        when(jwtService.isTokenValid("invalid-token")).thenReturn(false);

        jwtFilter.doFilter(request, response, filterChain);

        Assertions.assertEquals(403, response.getStatus());
        verify(filterChain, never()).doFilter(any(), any());
    }

    @Test
    @DisplayName("Вернуть 403, если токен Bearer пустой")
    void shouldReturn403WhenBearerTokenIsEmpty() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer ");
        var response = new MockHttpServletResponse();

        when(jwtService.isTokenValid("")).thenReturn(false);

        jwtFilter.doFilter(request, response, filterChain);

        Assertions.assertEquals(403, response.getStatus());
        verify(jwtService).isTokenValid("");
        verify(filterChain, never()).doFilter(any(), any());
    }

    @Test
    @DisplayName("Сначала проверить валидность токена перед извлечением email")
    void shouldValidateTokenBeforeExtractingEmail() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        var response = new MockHttpServletResponse();

        when(jwtService.isTokenValid("token")).thenReturn(true);
        when(jwtService.extractEmail("token")).thenReturn("test@mail.com");

        jwtFilter.doFilter(request, response, filterChain);

        InOrder inOrder = inOrder(jwtService);
        inOrder.verify(jwtService).isTokenValid("token");
        inOrder.verify(jwtService).extractEmail("token");
    }

    @Test
    @DisplayName("Сохранить email в качестве principal в SecurityContext")
    void shouldStoreEmailAsPrincipal() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        var response = new MockHttpServletResponse();

        when(jwtService.isTokenValid("token")).thenReturn(true);
        when(jwtService.extractEmail("token")).thenReturn("test@mail.com");

        jwtFilter.doFilter(request, response, filterChain);

        Assertions.assertEquals("test@mail.com", SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal());
    }

    @Test
    @DisplayName("Создать Authentication без authorities")
    void shouldCreateAuthenticationWithoutAuthorities() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        var response = new MockHttpServletResponse();

        when(jwtService.isTokenValid("token")).thenReturn(true);
        when(jwtService.extractEmail("token")).thenReturn("test@mail.com");

        jwtFilter.doFilter(request, response, filterChain);

        Assertions.assertTrue(SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .isEmpty());
    }

}