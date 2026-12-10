package com.cafeteria.web;

import com.cafeteria.entity.Empleado;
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
 * Controlador MVC para el inicio de sesión del personal de cafetería.
 */
@Named
@RequestScoped
@Getter
@Setter
public class LoginController {

    private String username;
    private String password;

    @Inject
    private AuthService authService;

    @Inject
    private SessionController sessionController;

    public String login() {
        try {
            Empleado empleado = authService.autenticar(username, password);
            sessionController.setCurrentUser(SessionUser.from(empleado));
            return "/pos.xhtml?faces-redirect=true";
        } catch (BusinessException ex) {
            FacesContext.getCurrentInstance().addMessage(
                    null, new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null)
            );
            return null;
        }
    }
}
