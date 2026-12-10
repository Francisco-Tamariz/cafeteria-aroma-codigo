package com.cafeteria.service;

import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.RolEmpleado;
import com.cafeteria.repository.EmpleadoRepository;
import com.cafeteria.validation.BusinessException;
import com.cafeteria.validation.ValidationUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Servicio de negocio para la gestión de empleados y baristas.
 */
@ApplicationScoped
@Slf4j
public class EmpleadoService {

    @Inject
    private EmpleadoRepository empleadoRepository;

    @Inject
    private AuthService authService;

    public EmpleadoService() {
        // Constructor requerido por CDI.
    }

    public List<Empleado> listarTodos() {
        return empleadoRepository.findAll();
    }

    public Empleado buscarPorId(Long id) {
        ValidationUtils.requireNotNull(id, "id");
        return empleadoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Empleado no encontrado con ID " + id, 404));
    }

    @Transactional
    public Empleado crear(String username, String password, String nombre,
                          String correo, String telefono, RolEmpleado rol, String turno) {
        return authService.registrar(username, password, nombre, correo, telefono, rol, turno);
    }

    @Transactional
    public Empleado actualizar(Long id, String nombre, String correo, String telefono,
                               RolEmpleado rol, String turno, Boolean activo) {
        Empleado existente = buscarPorId(id);

        String cleanNombre = ValidationUtils.requireText(nombre, "nombre", 120);
        String cleanCorreo = ValidationUtils.requireEmail(correo);
        String cleanTelefono = ValidationUtils.requirePhone(telefono);
        String cleanTurno = ValidationUtils.requireText(turno, "turno", 30).toUpperCase();

        empleadoRepository.findByCorreo(cleanCorreo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new BusinessException("Ya existe otro empleado con el correo " + cleanCorreo, 409);
                });

        existente.setNombre(cleanNombre);
        existente.setCorreo(cleanCorreo);
        existente.setTelefono(cleanTelefono);
        if (rol != null) {
            existente.setRol(rol);
        }
        existente.setTurno(cleanTurno);
        if (activo != null) {
            existente.setActivo(activo);
        }

        Empleado actualizado = empleadoRepository.save(existente);
        log.info("Empleado actualizado. id={}, username={}", actualizado.getId(), actualizado.getUsername());
        return actualizado;
    }

    @Transactional
    public void eliminar(Long id) {
        Empleado empleado = buscarPorId(id);
        empleadoRepository.delete(empleado);
        log.info("Empleado eliminado. id={}, username={}", empleado.getId(), empleado.getUsername());
    }
}
