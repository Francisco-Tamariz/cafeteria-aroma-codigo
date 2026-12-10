package com.cafeteria.web;

import com.cafeteria.entity.RolEmpleado;
import com.cafeteria.service.AuthService;
import com.cafeteria.validation.BusinessException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;

/**
 * Controlador MVC para el registro de nuevos baristas o cajeros.
 */
@Named
@RequestScoped
@Getter
@Setter
public class RegisterController {

    private String username;
    private String password;
    private String nombre;
    private String correo;
    private String telefono;
    private String turno = "MATUTINO";

    @Inject
    private AuthService authService;

    public String registrar() {
        try {
            authService.registrar(username, password, nombre, correo, telefono, RolEmpleado.BARISTA, turno);
            FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
            FacesContext.getCurrentInstance().addMessage(
                    null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Cuenta creada correctamente. Ya puedes iniciar sesión.", null)
            );
            return "/login.xhtml?faces-redirect=true";
        } catch (BusinessException ex) {
            FacesContext.getCurrentInstance().addMessage(
                    null, new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null)
            );
            return null;
        }
    }
}
