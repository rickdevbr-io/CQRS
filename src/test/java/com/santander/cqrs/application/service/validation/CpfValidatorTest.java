package com.santander.cqrs.application.service.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CpfValidatorTest {

    @InjectMocks
    private CpfValidator cpfValidator;

    @Test
    void shouldValidateValidCpf() {
        // CPFs válidos para teste
        assertTrue(cpfValidator.isValid("11144477735"));
        assertTrue(cpfValidator.isValid("12345678909"));
    }

    @Test
    void shouldRejectInvalidCpf() {
        // CPF com dígitos verificadores incorretos
        assertFalse(cpfValidator.isValid("11144477734"));
        assertFalse(cpfValidator.isValid("12345678901"));
    }

    @Test
    void shouldRejectCpfWithAllSameDigits() {
        assertFalse(cpfValidator.isValid("11111111111"));
        assertFalse(cpfValidator.isValid("00000000000"));
        assertFalse(cpfValidator.isValid("99999999999"));
    }

    @Test
    void shouldRejectInvalidFormat() {
        assertFalse(cpfValidator.isValid(null));
        assertFalse(cpfValidator.isValid(""));
        assertFalse(cpfValidator.isValid("123456789"));
        assertFalse(cpfValidator.isValid("123456789012"));
        assertFalse(cpfValidator.isValid("1234567890a"));
        assertFalse(cpfValidator.isValid("123.456.789-09"));
    }
}
