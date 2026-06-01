package ru.emobile.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.emobile.auth.service.VerificationCodeStorageService;

@RestController
@RequestMapping("/debug")
@RequiredArgsConstructor
public class DebugController {

    private final VerificationCodeStorageService codeStorageService;

    @GetMapping("/redis-test")
    public String redisTest() {
        String email = "test@mail.com";
        String code = "123456";

        codeStorageService.save(email, code);

        String retrieved = codeStorageService.get(email);

        codeStorageService.delete(email);

        return "Stored code: " + retrieved;
    }
}
