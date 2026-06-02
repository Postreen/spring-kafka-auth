package ru.emobile.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.emobile.auth.dto.api.AuthTokenResponse;
import ru.emobile.auth.dto.api.EmailRequest;
import ru.emobile.auth.dto.api.VerificationCodeRequest;
import ru.emobile.auth.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;

    @Override
    @PostMapping("/request-code")
    public ResponseEntity<String> requestCode(@Valid @RequestBody EmailRequest request) {
        authService.generateCode(request.email());
        return ResponseEntity.ok("Code requested, check logs.");
    }

    @Override
    @PostMapping("/verify")
    public AuthTokenResponse verifyCode(@Valid @RequestBody VerificationCodeRequest request) {
        String token = authService.verifyCodeAndGetToken(request.email(), request.code());
        return new AuthTokenResponse(token);
    }

    @GetMapping("/test")
    public String test(Authentication authentication) {
        return "Secure. Hello " + authentication.getName();
    }
}
