package com.cafeteria.validation;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Utilidad centralizada de validaciones de backend para evitar código duplicado
 * entre servicios, controladores JSF y recursos REST.
 */
public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s()]{8,20}$");

    private static final Pattern CODE_PATTERN =
            Pattern.compile("^[A-Za-z0-9_-]{3,30}$");

    private ValidationUtils() {
        // Clase utilitaria: no instanciable.
    }

    public static String requireText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("El campo '" + fieldName + "' es obligatorio.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessException(
                    "El campo '" + fieldName + "' excede el máximo de " + maxLength + " caracteres."
            );
        }
        return trimmed;
    }

    public static String optionalText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessException(
                    "El campo '" + fieldName + "' excede el máximo de " + maxLength + " caracteres."
            );
        }
        return trimmed;
    }

    public static String requireCode(String code, String fieldName) {
        String clean = requireText(code, fieldName, 30).toUpperCase();
        if (!CODE_PATTERN.matcher(clean).matches()) {
            throw new BusinessException(
                    "El campo '" + fieldName + "' debe tener entre 3 y 30 caracteres alfanuméricos o guiones."
            );
        }
        return clean;
    }

    public static String requireEmail(String email) {
        String clean = requireText(email, "correo", 120).toLowerCase();
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            throw new BusinessException("El formato del correo electrónico es inválido.");
        }
        return clean;
    }

    public static String requirePhone(String phone) {
        String clean = requireText(phone, "teléfono", 20);
        if (!PHONE_PATTERN.matcher(clean).matches()) {
            throw new BusinessException("El formato del teléfono debe contener entre 8 y 20 dígitos o signos válidos.");
        }
        return clean;
    }

    public static BigDecimal requirePositiveAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El campo '" + fieldName + "' debe ser mayor a cero.");
        }
        return amount;
    }

    public static BigDecimal requireNonNegativeAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("El campo '" + fieldName + "' no puede ser negativo.");
        }
        return amount;
    }

    public static int requireNonNegativeInt(Integer value, String fieldName) {
        if (value == null || value < 0) {
            throw new BusinessException("El campo '" + fieldName + "' debe ser un entero mayor o igual a cero.");
        }
        return value;
    }

    public static int requirePositiveInt(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new BusinessException("El campo '" + fieldName + "' debe ser mayor a cero.");
        }
        return value;
    }

    public static <T> T requireNotNull(T value, String fieldName) {
        if (value == null) {
            throw new BusinessException("El campo '" + fieldName + "' es obligatorio.");
        }
        return value;
    }
}
