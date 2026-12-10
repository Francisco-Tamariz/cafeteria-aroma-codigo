package com.cafeteria.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Configuración raíz de Jakarta RESTful Web Services (JAX-RS) bajo el prefijo {@code /api}.
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
