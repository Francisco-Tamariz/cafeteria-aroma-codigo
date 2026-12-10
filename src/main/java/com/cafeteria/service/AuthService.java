package com.cafeteria.service;

import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.RolEmpleado;
import com.cafeteria.repository.EmpleadoRepository;
import com.cafeteria.security.PasswordService;
import com.cafeteria.validation.BusinessException;
import com.cafeteria.validation.ValidationUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio de autenticación y registro de personal de la cafetería.
 */
@ApplicationScoped
@Slf4j
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    @Inject
    private EmpleadoRepository empleadoRepository;

    @Inject
    private PasswordService passwordService;

    public AuthService() {
        // Constructor requerido por CDI.
    }

    /**
     * Valida credenciales y retorna el empleado activo autenticado.
     */
    public Empleado autenticar(String username, String password) {
        String cleanUser = ValidationUtils.requireText(username, "usuario", 60).toLowerCase();
        if (password == null || password.isBlank()) {
            throw new BusinessException("La contraseña es obligatoria.");
        }

        Empleado empleado = empleadoRepository.findByUsername(cleanUser)
                .orElseThrow(() -> new BusinessException("Usuario o contraseña incorrectos.", 401));

        if (!Boolean.TRUE.equals(empleado.getActivo())) {
            throw new BusinessException("La cuenta del empleado se encuentra inactiva.", 403);
        }

        if (!passwordService.matches(password, empleado.getPasswordHash())) {
            throw new BusinessException("Usuario o contraseña incorrectos.", 401);
        }

        log.info("Inicio de sesión exitoso. username={}, rol={}", empleado.getUsername(), empleado.getRol());
        return empleado;
    }

    /**
     * Registra un nuevo empleado/barista con contraseña cifrada en BCrypt.
     */
    @Transactional
    public Empleado registrar(String username, String password, String nombre,
                              String correo, String telefono, RolEmpleado rol, String turno) {
        String cleanUser = ValidationUtils.requireText(username, "usuario", 60).toLowerCase();
        validatePassword(password);
        String cleanNombre = ValidationUtils.requireText(nombre, "nombre", 120);
        String cleanCorreo = ValidationUtils.requireEmail(correo);
        String cleanTelefono = ValidationUtils.requirePhone(telefono);
        String cleanTurno = ValidationUtils.optionalText(turno, "turno", 30);

        if (empleadoRepository.findByUsername(cleanUser).isPresent()) {
            throw new BusinessException("El nombre de usuario ya está registrado.", 409);
        }
        if (empleadoRepository.findByCorreo(cleanCorreo).isPresent()) {
            throw new BusinessException("El correo electrónico ya está registrado.", 409);
        }

        Empleado nuevo = Empleado.builder()
                .username(cleanUser)
                .passwordHash(passwordService.hash(password))
                .nombre(cleanNombre)
                .correo(cleanCorreo)
                .telefono(cleanTelefono)
                .rol(rol != null ? rol : RolEmpleado.BARISTA)
                .turno(cleanTurno != null ? cleanTurno.toUpperCase() : "MATUTINO")
                .activo(Boolean.TRUE)
                .build();

        Empleado guardado = empleadoRepository.save(nuevo);
        log.info("Empleado registrado. id={}, username={}", guardado.getId(), guardado.getUsername());
        return guardado;
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessException(
                    "La contraseña debe tener al menos " + MIN_PASSWORD_LENGTH + " caracteres."
            );
        }
    }
}
