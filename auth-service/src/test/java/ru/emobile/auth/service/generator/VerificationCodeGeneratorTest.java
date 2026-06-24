package ru.emobile.auth.service.generator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.emobile.auth.service.generator.VerificationCodeGenerator;

import static org.junit.jupiter.api.Assertions.*;

class VerificationCodeGeneratorTest {

    private final VerificationCodeGenerator generator =
            new VerificationCodeGenerator();

    @Test
    @DisplayName("Должен генерировать шестизначный цифровой код")
    void generate_shouldReturnSixDigitCode() {
        String code = generator.generate();

        assertNotNull(code);
        assertEquals(6, code.length());
        assertTrue(code.matches("\\d{6}"));
    }
}
