package com.cafeteria.web;

import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.RolEmpleado;
import jakarta.faces.component.UIViewRoot;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WebControllersTest {

    @Test
    void localeControllerCambiaIdiomaYRechazaNoSoportados() {
        LocaleController controller = new LocaleController();
        assertEquals("es", controller.getLanguage());
        assertEquals(Locale.forLanguageTag("es"), controller.getLocale());

        controller.setLanguage("en");
        assertEquals("en", controller.getLanguage());
        assertEquals(Locale.forLanguageTag("en"), controller.getLocale());

        controller.setLanguage("de");
        assertEquals("en", controller.getLanguage());

        controller.setLanguage(null);
        assertEquals("en", controller.getLanguage());

        FacesContext facesContext = mock(FacesContext.class);
        UIViewRoot viewRoot = mock(UIViewRoot.class);
        when(facesContext.getViewRoot()).thenReturn(viewRoot);
        when(viewRoot.getViewId()).thenReturn("/pos.xhtml");

        try (MockedStatic<FacesContext> mocked = mockStatic(FacesContext.class)) {
            mocked.when(FacesContext::getCurrentInstance).thenReturn(facesContext);
            String redirect = controller.changeLanguage();
            assertEquals("/pos.xhtml?faces-redirect=true", redirect);
            verify(viewRoot).setLocale(Locale.forLanguageTag("en"));
        }
    }

    @Test
    void sessionControllerYSessionUserFuncionanCorrectamente() {
        SessionController session = new SessionController();
        assertFalse(session.isLoggedIn());
        assertFalse(session.isAdmin());
        assertEquals("/login.xhtml?faces-redirect=true", session.requireLogin());

        Empleado admin = Empleado.builder()
                .id(1L).username("admin").nombre("Ana Sofía").rol(RolEmpleado.ADMIN).build();
        SessionUser user = SessionUser.from(admin);
        assertEquals(1L, user.getId());
        assertEquals("admin", user.getUsername());
        assertEquals("Ana Sofía", user.getNombre());
        assertEquals(RolEmpleado.ADMIN, user.getRol());

        session.setCurrentUser(user);
        assertTrue(session.isLoggedIn());
        assertTrue(session.isAdmin());
        assertNull(session.requireLogin());

        FacesContext facesContext = mock(FacesContext.class);
        ExternalContext externalContext = mock(ExternalContext.class);
        when(facesContext.getExternalContext()).thenReturn(externalContext);

        try (MockedStatic<FacesContext> mocked = mockStatic(FacesContext.class)) {
            mocked.when(FacesContext::getCurrentInstance).thenReturn(facesContext);
            assertEquals("/login.xhtml?faces-redirect=true", session.logout());
            verify(externalContext).invalidateSession();
        }
        assertFalse(session.isLoggedIn());
    }
}
