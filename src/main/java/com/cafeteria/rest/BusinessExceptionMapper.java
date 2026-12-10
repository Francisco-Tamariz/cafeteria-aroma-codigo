package com.cafeteria.rest;

import com.cafeteria.rest.dto.ApiError;
import com.cafeteria.validation.BusinessException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

/**
 * Traduce excepciones de negocio a respuestas JSON estandarizadas con el código HTTP adecuado.
 */
@Provider
public class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {

    @Override
    public Response toResponse(BusinessException exception) {
        int statusCode = exception.getStatusCode();
        Response.Status status = Response.Status.fromStatusCode(statusCode);
        String reason = status != null ? status.getReasonPhrase() : "Business Error";

        ApiError body = ApiError.builder()
                .status(statusCode)
                .error(reason)
                .message(exception.getMessage())
                .timestamp(LocalDateTime.now().toString())
                .build();

        return Response.status(statusCode)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }
}
