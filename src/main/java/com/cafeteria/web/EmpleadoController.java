package com.cafeteria.web;

import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.RolEmpleado;
import com.cafeteria.service.EmpleadoService;
import com.cafeteria.validation.BusinessException;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador MVC para la gestión de empleados y baristas.
 */
@Named
@ViewScoped
@Getter
@Setter
public class EmpleadoController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EmpleadoService empleadoService;

    private List<Empleado> empleados = new ArrayList<>();

    private Long editandoId;
    private String username;
    private String password;
    private String nombre;
    private String correo;
    private String telefono;
    private RolEmpleado rol = RolEmpleado.BARISTA;
    private String turno = "MATUTINO";
    private Boolean activo = Boolean.TRUE;

    @PostConstruct
    public void init() {
        recargar();
    }

    public RolEmpleado[] getRoles() {
        return RolEmpleado.values();
    }

    public void recargar() {
        empleados = empleadoService.listarTodos();
    }

    public void guardar() {
        try {
            if (editandoId == null) {
                empleadoService.crear(username, password, nombre, correo, telefono, rol, turno);
                addMessage(FacesMessage.SEVERITY_INFO, "Empleado registrado correctamente.");
            } else {
                empleadoService.actualizar(editandoId, nombre, correo, telefono, rol, turno, activo);
                addMessage(FacesMessage.SEVERITY_INFO, "Empleado actualizado correctamente.");
            }
            limpiarFormulario();
            recargar();
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void editar(Empleado empleado) {
        this.editandoId = empleado.getId();
        this.username = empleado.getUsername();
        this.password = null;
        this.nombre = empleado.getNombre();
        this.correo = empleado.getCorreo();
        this.telefono = empleado.getTelefono();
        this.rol = empleado.getRol();
        this.turno = empleado.getTurno();
        this.activo = empleado.getActivo();
    }

    public void eliminar(Long id) {
        try {
            empleadoService.eliminar(id);
            if (id != null && id.equals(editandoId)) {
                limpiarFormulario();
            }
            recargar();
            addMessage(FacesMessage.SEVERITY_INFO, "Empleado eliminado.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void limpiarFormulario() {
        editandoId = null;
        username = null;
        password = null;
        nombre = null;
        correo = null;
        telefono = null;
        rol = RolEmpleado.BARISTA;
        turno = "MATUTINO";
        activo = Boolean.TRUE;
    }

    private void addMessage(FacesMessage.Severity severity, String text) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, text, null));
        }
    }
}
