package com.cafeteria.service;

import com.cafeteria.entity.Insumo;
import com.cafeteria.entity.UnidadMedida;
import com.cafeteria.repository.InsumoRepository;
import com.cafeteria.validation.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsumoServiceTest {

    @Mock
    private InsumoRepository insumoRepository;

    @InjectMocks
    private InsumoService insumoService;

    @Test
    void crudYMovimientosDeStockFuncionanCorrectamente() {
        when(insumoRepository.findByCodigo("INS-001")).thenReturn(Optional.empty());
        when(insumoRepository.save(any(Insumo.class))).thenAnswer(inv -> {
            Insumo ins = inv.getArgument(0);
            if (ins.getId() == null) {
                ins.setId(1L);
            }
            return ins;
        });

        Insumo creado = insumoService.crear(
                "ins-001", "Café Chiapas", UnidadMedida.KILOGRAMOS,
                new BigDecimal("10.00"), new BigDecimal("3.00"), new BigDecimal("320.00"), "Tostadores Sur"
        );
        assertEquals("INS-001", creado.getCodigo());
        assertFalse(creado.isBajoStock());

        when(insumoRepository.findAll()).thenReturn(List.of(creado));
        when(insumoRepository.findBajoStock()).thenReturn(List.of());
        assertEquals(1, insumoService.listarTodos().size());
        assertTrue(insumoService.listarBajoStock().isEmpty());

        when(insumoRepository.findById(1L)).thenReturn(Optional.of(creado));
        Insumo trasEntrada = insumoService.registrarEntrada(1L, new BigDecimal("5.50"));
        assertEquals(new BigDecimal("15.50"), trasEntrada.getStockActual());

        Insumo trasConsumo = insumoService.registrarConsumo(1L, new BigDecimal("13.00"));
        assertEquals(new BigDecimal("2.50"), trasConsumo.getStockActual());
        assertTrue(trasConsumo.isBajoStock());

        assertThrows(BusinessException.class, () -> insumoService.registrarConsumo(1L, new BigDecimal("5.00")));

        when(insumoRepository.findByCodigo("INS-001")).thenReturn(Optional.of(creado));
        Insumo actualizado = insumoService.actualizar(
                1L, "INS-001", "Café Chiapas Orgánico", UnidadMedida.KILOGRAMOS,
                new BigDecimal("8.00"), new BigDecimal("4.00"), new BigDecimal("350.00"), "Tostadores Sur"
        );
        assertEquals("Café Chiapas Orgánico", actualizado.getNombre());

        insumoService.eliminar(1L);
        verify(insumoRepository).delete(creado);
    }

    @Test
    void rechazaDuplicadosYNoEncontrados() {
        Insumo existente = Insumo.builder().id(1L).codigo("INS-001").build();
        Insumo otro = Insumo.builder().id(2L).codigo("INS-002").build();

        when(insumoRepository.findByCodigo("INS-001")).thenReturn(Optional.of(existente));
        assertThrows(BusinessException.class, () -> insumoService.crear(
                "INS-001", "Dup", UnidadMedida.LITROS, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.TEN, "Prov"
        ));

        when(insumoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(insumoRepository.findByCodigo("INS-002")).thenReturn(Optional.of(otro));
        assertThrows(BusinessException.class, () -> insumoService.actualizar(
                1L, "INS-002", "Choque", UnidadMedida.LITROS, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.TEN, "Prov"
        ));

        when(insumoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> insumoService.buscarPorId(99L));
    }
}
