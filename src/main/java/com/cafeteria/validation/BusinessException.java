package com.cafeteria.validation;

/**
 * Excepción de dominio utilizada para señalar violaciones a reglas de negocio
 * o errores de validación de entrada, con soporte opcional para código HTTP.
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int statusCode;

    public BusinessException(String message) {
        this(message, 400);
    }

    public BusinessException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
