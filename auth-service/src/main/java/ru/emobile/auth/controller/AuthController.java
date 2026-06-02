package ru.emobile.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.emobile.auth.dto.RequestCodeRequest;
import ru.emobile.auth.dto.TokenResponse;
import ru.emobile.auth.dto.VerificationCodeRequest;
import ru.emobile.auth.service.AuthService;
import ru.emobile.auth.security.JwtService;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    @PostMapping("/request-code")
    public ResponseEntity<String> requestCode(@Valid @RequestBody RequestCodeRequest request) {
        authService.generateCode(request.email());
        return ResponseEntity.ok("Code requested, check logs.");
    }

    @PostMapping("/verify")
    public ResponseEntity<TokenResponse> verifyCode(@Valid @RequestBody VerificationCodeRequest request) {
        authService.verifyCode(request.email(), request.code());

        String token = jwtService.generateToken(request.email());
        return ResponseEntity.ok(new TokenResponse(token));
    }
}
