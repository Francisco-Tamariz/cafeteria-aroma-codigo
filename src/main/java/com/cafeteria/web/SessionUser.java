package com.cafeteria.web;

import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.RolEmpleado;

import java.io.Serializable;

/**
 * Representación ligera del empleado autenticado en la sesión HTTP.
 */
public class SessionUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String username;
    private final String nombre;
    private final RolEmpleado rol;

    public SessionUser(Long id, String username, String nombre, RolEmpleado rol) {
        this.id = id;
        this.username = username;
        this.nombre = nombre;
        this.rol = rol;
    }

    public static SessionUser from(Empleado empleado) {
        return new SessionUser(
                empleado.getId(),
                empleado.getUsername(),
                empleado.getNombre(),
                empleado.getRol()
        );
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNombre() {
        return nombre;
    }

    public RolEmpleado getRol() {
        return rol;
    }
}
