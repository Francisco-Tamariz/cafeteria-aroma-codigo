package com.cafeteria.web;

import com.cafeteria.entity.RolEmpleado;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Controlador de sesión que resguarda las vistas protegidas de la cafetería.
 */
@Named
@SessionScoped
public class SessionController implements Serializable {

    private static final long serialVersionUID = 1L;

    private SessionUser currentUser;

    public SessionUser getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(SessionUser currentUser) {
        this.currentUser = currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRol() == RolEmpleado.ADMIN;
    }

    public String requireLogin() {
        if (!isLoggedIn()) {
            return "/login.xhtml?faces-redirect=true";
        }
        return null;
    }

    public String logout() {
        this.currentUser = null;
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null && context.getExternalContext() != null) {
            context.getExternalContext().invalidateSession();
        }
        return "/login.xhtml?faces-redirect=true";
    }
}
