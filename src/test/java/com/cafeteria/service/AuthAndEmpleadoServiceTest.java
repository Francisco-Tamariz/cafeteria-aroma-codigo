package com.cafeteria.service;

import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.RolEmpleado;
import com.cafeteria.repository.EmpleadoRepository;
import com.cafeteria.security.PasswordService;
import com.cafeteria.validation.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthAndEmpleadoServiceTest {

    @Mock
    private EmpleadoRepository empleadoRepository;

    @Mock
    private PasswordService passwordService;

    @InjectMocks
    private AuthService authService;

    @Mock
    private AuthService authServiceMock;

    @InjectMocks
    private EmpleadoService empleadoService;

    @Test
    void autenticarValidaCredencialesYEstadoActivo() {
        Empleado activo = Empleado.builder()
                .id(1L).username("admin").passwordHash("hashed").activo(true).rol(RolEmpleado.ADMIN).build();
        Empleado inactivo = Empleado.builder()
                .id(2L).username("baja").passwordHash("hashed").activo(false).rol(RolEmpleado.BARISTA).build();

        when(empleadoRepository.findByUsername("admin")).thenReturn(Optional.of(activo));
        when(passwordService.matches("secret123", "hashed")).thenReturn(true);
        assertSame(activo, authService.autenticar("ADMIN", "secret123"));

        when(passwordService.matches("mal", "hashed")).thenReturn(false);
        assertEquals(401, assertThrows(BusinessException.class, () -> authService.autenticar("admin", "mal")).getStatusCode());

        assertThrows(BusinessException.class, () -> authService.autenticar("admin", "  "));

        when(empleadoRepository.findByUsername("baja")).thenReturn(Optional.of(inactivo));
        assertEquals(403, assertThrows(BusinessException.class, () -> authService.autenticar("baja", "secret123")).getStatusCode());

        when(empleadoRepository.findByUsername("nadie")).thenReturn(Optional.empty());
        assertEquals(401, assertThrows(BusinessException.class, () -> authService.autenticar("nadie", "secret123")).getStatusCode());
    }

    @Test
    void registrarValidaUnicidadYLongitudDePassword() {
        assertThrows(BusinessException.class, () -> authService.registrar(
                "user", "123", "Nombre", "u@cafe.mx", "5512345678", RolEmpleado.BARISTA, "MATUTINO"
        ));

        when(empleadoRepository.findByUsername("carlos")).thenReturn(Optional.empty());
        when(empleadoRepository.findByCorreo("carlos@cafe.mx")).thenReturn(Optional.empty());
        when(passwordService.hash("Clave123")).thenReturn("bcryptHash");
        when(empleadoRepository.save(any(Empleado.class))).thenAnswer(inv -> {
            Empleado e = inv.getArgument(0);
            e.setId(5L);
            return e;
        });

        Empleado nuevo = authService.registrar("Carlos", "Clave123", "Carlos L.", "carlos@cafe.mx", "5512345678", null, null);
        assertEquals("carlos", nuevo.getUsername());
        assertEquals(RolEmpleado.BARISTA, nuevo.getRol());
        assertEquals("MATUTINO", nuevo.getTurno());

        when(empleadoRepository.findByUsername("carlos")).thenReturn(Optional.of(nuevo));
        assertEquals(409, assertThrows(BusinessException.class, () -> authService.registrar(
                "carlos", "Clave123", "Carlos", "otro@cafe.mx", "5512345678", RolEmpleado.BARISTA, "VESPERTINO"
        )).getStatusCode());

        when(empleadoRepository.findByUsername("nuevo")).thenReturn(Optional.empty());
        when(empleadoRepository.findByCorreo("carlos@cafe.mx")).thenReturn(Optional.of(nuevo));
        assertEquals(409, assertThrows(BusinessException.class, () -> authService.registrar(
                "nuevo", "Clave123", "Otro", "carlos@cafe.mx", "5512345678", RolEmpleado.CAJERO, "VESPERTINO"
        )).getStatusCode());
    }

    @Test
    void empleadoServiceCrudCompleto() {
        Empleado e1 = Empleado.builder().id(1L).username("ana").correo("ana@cafe.mx").rol(RolEmpleado.ADMIN).turno("MATUTINO").activo(true).build();
        Empleado e2 = Empleado.builder().id(2L).username("luis").correo("luis@cafe.mx").build();

        when(empleadoRepository.findAll()).thenReturn(List.of(e1));
        assertEquals(1, empleadoService.listarTodos().size());

        when(authServiceMock.registrar("ana", "Clave123", "Ana", "ana@cafe.mx", "5512345678", RolEmpleado.ADMIN, "MATUTINO"))
                .thenReturn(e1);
        assertSame(e1, empleadoService.crear("ana", "Clave123", "Ana", "ana@cafe.mx", "5512345678", RolEmpleado.ADMIN, "MATUTINO"));

        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(e1));
        when(empleadoRepository.findByCorreo("ana@cafe.mx")).thenReturn(Optional.of(e1));
        when(empleadoRepository.save(any(Empleado.class))).thenAnswer(inv -> inv.getArgument(0));

        Empleado actualizado = empleadoService.actualizar(1L, "Ana Sofía", "ana@cafe.mx", "5599887766", RolEmpleado.ADMIN, "vespertino", true);
        assertEquals("VESPERTINO", actualizado.getTurno());

        when(empleadoRepository.findByCorreo("luis@cafe.mx")).thenReturn(Optional.of(e2));
        assertThrows(BusinessException.class, () -> empleadoService.actualizar(1L, "Ana", "luis@cafe.mx", "5599887766", null, "MIXTO", null));

        empleadoService.eliminar(1L);
        verify(empleadoRepository).delete(e1);

        when(empleadoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> empleadoService.buscarPorId(99L));
    }
}
