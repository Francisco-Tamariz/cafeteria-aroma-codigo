package com.cafeteria.web;

import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.TipoMembresia;
import com.cafeteria.service.ClienteService;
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
 * Controlador MVC para la administración de clientes y membresías de fidelidad.
 */
@Named
@ViewScoped
@Getter
@Setter
public class ClienteController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ClienteService clienteService;

    private List<Cliente> clientes = new ArrayList<>();

    private Long editandoId;
    private String nombre;
    private String correo;
    private String telefono;
    private TipoMembresia tipoMembresia = TipoMembresia.REGULAR;
    private Boolean activo = Boolean.TRUE;

    @PostConstruct
    public void init() {
        recargar();
    }

    public TipoMembresia[] getTiposMembresia() {
        return TipoMembresia.values();
    }

    public void recargar() {
        clientes = clienteService.listarTodos();
    }

    public void guardar() {
        try {
            if (editandoId == null) {
                clienteService.crear(nombre, correo, telefono, tipoMembresia);
                addMessage(FacesMessage.SEVERITY_INFO, "Cliente registrado correctamente.");
            } else {
                clienteService.actualizar(editandoId, nombre, correo, telefono, tipoMembresia, activo);
                addMessage(FacesMessage.SEVERITY_INFO, "Cliente actualizado correctamente.");
            }
            limpiarFormulario();
            recargar();
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void editar(Cliente cliente) {
        this.editandoId = cliente.getId();
        this.nombre = cliente.getNombre();
        this.correo = cliente.getCorreo();
        this.telefono = cliente.getTelefono();
        this.tipoMembresia = cliente.getTipoMembresia();
        this.activo = cliente.getActivo();
    }

    public void eliminar(Long id) {
        try {
            clienteService.eliminar(id);
            if (id != null && id.equals(editandoId)) {
                limpiarFormulario();
            }
            recargar();
            addMessage(FacesMessage.SEVERITY_INFO, "Cliente eliminado.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void limpiarFormulario() {
        editandoId = null;
        nombre = null;
        correo = null;
        telefono = null;
        tipoMembresia = TipoMembresia.REGULAR;
        activo = Boolean.TRUE;
    }

    private void addMessage(FacesMessage.Severity severity, String text) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, text, null));
        }
    }
}
