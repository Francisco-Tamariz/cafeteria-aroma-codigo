package com.cafeteria.validation;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilsTest {

    @Test
    void validaTextosYCodigos() {
        assertEquals("Latte", ValidationUtils.requireText("  Latte  ", "nombre", 50));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireText(null, "nombre", 50));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireText("   ", "nombre", 50));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireText("abcdef", "nombre", 3));

        assertNull(ValidationUtils.optionalText(null, "notas", 10));
        assertNull(ValidationUtils.optionalText("   ", "notas", 10));
        assertEquals("sin hielo", ValidationUtils.optionalText(" sin hielo ", "notas", 20));
        assertThrows(BusinessException.class, () -> ValidationUtils.optionalText("123456", "notas", 3));

        assertEquals("CAF-001", ValidationUtils.requireCode(" caf-001 ", "código"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireCode("ab", "código"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireCode("CAF 001!", "código"));
    }

    @Test
    void validaCorreoTelefonoYMontos() {
        assertEquals("ana@cafe.mx", ValidationUtils.requireEmail(" ANA@CAFE.MX "));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireEmail("correo-invalido"));

        assertEquals("55-1234-5678", ValidationUtils.requirePhone(" 55-1234-5678 "));
        assertThrows(BusinessException.class, () -> ValidationUtils.requirePhone("123"));

        assertEquals(new BigDecimal("10.00"), ValidationUtils.requirePositiveAmount(new BigDecimal("10.00"), "precio"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requirePositiveAmount(null, "precio"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requirePositiveAmount(BigDecimal.ZERO, "precio"));

        assertEquals(BigDecimal.ZERO, ValidationUtils.requireNonNegativeAmount(BigDecimal.ZERO, "stock"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireNonNegativeAmount(null, "stock"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireNonNegativeAmount(new BigDecimal("-1"), "stock"));

        assertEquals(0, ValidationUtils.requireNonNegativeInt(0, "stock"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireNonNegativeInt(null, "stock"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireNonNegativeInt(-1, "stock"));

        assertEquals(2, ValidationUtils.requirePositiveInt(2, "cantidad"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requirePositiveInt(null, "cantidad"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requirePositiveInt(0, "cantidad"));

        assertEquals("ok", ValidationUtils.requireNotNull("ok", "valor"));
        assertThrows(BusinessException.class, () -> ValidationUtils.requireNotNull(null, "valor"));
    }
}
