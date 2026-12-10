package com.cafeteria.service;

import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.TipoMembresia;
import com.cafeteria.repository.ClienteRepository;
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
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void crudYAcumulacionDePuntosConAscensoDeMembresia() {
        when(clienteRepository.findByCorreo("diego@cafe.mx")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            if (c.getId() == null) {
                c.setId(1L);
            }
            return c;
        });

        Cliente creado = clienteService.crear("Diego", "DIEGO@CAFE.MX", "5511223344", null);
        assertEquals(TipoMembresia.REGULAR, creado.getTipoMembresia());
        assertEquals(0, creado.getPuntosFidelidad());

        when(clienteRepository.findAll()).thenReturn(List.of(creado));
        when(clienteRepository.findActivos()).thenReturn(List.of(creado));
        assertEquals(1, clienteService.listarTodos().size());
        assertEquals(1, clienteService.listarActivos().size());

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(creado));
        // Sin puntos ganados devuelve sin cambios
        assertEquals(0, clienteService.acumularPuntos(1L, 0).getPuntosFidelidad());

        // 120 puntos -> sube a FRECUENTE
        Cliente frecuente = clienteService.acumularPuntos(1L, 120);
        assertEquals(TipoMembresia.FRECUENTE, frecuente.getTipoMembresia());
        assertEquals(120, frecuente.getPuntosFidelidad());

        // +200 puntos = 320 -> sube a VIP
        Cliente vip = clienteService.acumularPuntos(1L, 200);
        assertEquals(TipoMembresia.VIP, vip.getTipoMembresia());
        assertEquals(320, vip.getPuntosFidelidad());

        when(clienteRepository.findByCorreo("diego@cafe.mx")).thenReturn(Optional.of(creado));
        Cliente actualizado = clienteService.actualizar(1L, "Diego H.", "diego@cafe.mx", "5599887766", TipoMembresia.VIP, true);
        assertEquals("Diego H.", actualizado.getNombre());

        clienteService.eliminar(1L);
        verify(clienteRepository).delete(creado);
    }

    @Test
    void rechazaCorreoDuplicadoYClienteNoEncontrado() {
        Cliente c1 = Cliente.builder().id(1L).correo("a@cafe.mx").build();
        Cliente c2 = Cliente.builder().id(2L).correo("b@cafe.mx").build();

        when(clienteRepository.findByCorreo("a@cafe.mx")).thenReturn(Optional.of(c1));
        assertThrows(BusinessException.class, () -> clienteService.crear("Ana", "a@cafe.mx", "5511223344", TipoMembresia.REGULAR));

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(c1));
        when(clienteRepository.findByCorreo("b@cafe.mx")).thenReturn(Optional.of(c2));
        assertThrows(BusinessException.class, () -> clienteService.actualizar(1L, "Ana", "b@cafe.mx", "5511223344", null, null));

        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> clienteService.buscarPorId(99L));
    }
}
