package ru.emobile.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.emobile.auth.dto.RequestCodeRequest;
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
    public ResponseEntity<String> requestCode(@RequestBody RequestCodeRequest request) {
        authService.generateCode(request.email());
        return ResponseEntity.ok("Code requested, check logs.");
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, String>> verifyCode(@RequestBody VerificationCodeRequest request) {
        boolean ok = authService.verifyCode(request.email(), request.code());
        if (!ok) return ResponseEntity.status(400).body(Map.of("error", "Invalid or expired code"));

        String token = jwtService.generateToken(request.email());
        return ResponseEntity.ok(Map.of("accessToken", token));
    }


}
