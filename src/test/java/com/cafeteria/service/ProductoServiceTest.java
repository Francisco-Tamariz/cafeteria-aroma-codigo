package com.cafeteria.service;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Producto;
import com.cafeteria.repository.ProductoRepository;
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
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void listarYFiltrarDeleganAlRepositorio() {
        Producto p = Producto.builder().id(1L).codigo("CAF-001").nombre("Espresso").build();
        when(productoRepository.findAll()).thenReturn(List.of(p));
        when(productoRepository.findDisponibles()).thenReturn(List.of(p));
        when(productoRepository.findByCategoria(CategoriaProducto.BEBIDA_CALIENTE)).thenReturn(List.of(p));

        assertEquals(1, productoService.listarTodos().size());
        assertEquals(1, productoService.listarDisponibles().size());
        assertEquals(1, productoService.listarPorCategoria(null).size());
        assertEquals(1, productoService.listarPorCategoria(CategoriaProducto.BEBIDA_CALIENTE).size());
    }

    @Test
    void crearGuardaProductoValidoYRechazaCodigoDuplicado() {
        when(productoRepository.findByCodigo("CAF-010")).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto prod = inv.getArgument(0);
            prod.setId(10L);
            return prod;
        });

        Producto creado = productoService.crear(
                "caf-010", "Mocha", "Con cacao", CategoriaProducto.BEBIDA_CALIENTE,
                new BigDecimal("70.00"), 15, null
        );

        assertEquals(10L, creado.getId());
        assertEquals("CAF-010", creado.getCodigo());
        assertTrue(creado.getDisponible());

        when(productoRepository.findByCodigo("CAF-010")).thenReturn(Optional.of(creado));
        BusinessException dup = assertThrows(BusinessException.class, () -> productoService.crear(
                "CAF-010", "Otro", null, CategoriaProducto.BEBIDA_CALIENTE, new BigDecimal("50.00"), 5, true
        ));
        assertEquals(409, dup.getStatusCode());
    }

    @Test
    void crearConStockCeroMarcaNoDisponible() {
        when(productoRepository.findByCodigo("POS-010")).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto creado = productoService.crear(
                "POS-010", "Brownie", null, CategoriaProducto.POSTRE, new BigDecimal("45.00"), 0, true
        );
        assertFalse(creado.getDisponible());
    }

    @Test
    void actualizarValidaExistenciaYCodigoUnico() {
        Producto existente = Producto.builder()
                .id(1L).codigo("CAF-001").nombre("Espresso").categoria(CategoriaProducto.BEBIDA_CALIENTE)
                .precio(new BigDecimal("45.00")).stock(10).disponible(true).build();
        Producto otro = Producto.builder().id(2L).codigo("CAF-002").build();

        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(productoRepository.findByCodigo("CAF-001")).thenReturn(Optional.of(existente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto actualizado = productoService.actualizar(
                1L, "CAF-001", "Espresso Doble", "Intenso", CategoriaProducto.BEBIDA_CALIENTE,
                new BigDecimal("50.00"), 20, null
        );
        assertEquals("Espresso Doble", actualizado.getNombre());
        assertEquals(new BigDecimal("50.00"), actualizado.getPrecio());

        when(productoRepository.findByCodigo("CAF-002")).thenReturn(Optional.of(otro));
        assertThrows(BusinessException.class, () -> productoService.actualizar(
                1L, "CAF-002", "Choque", null, CategoriaProducto.BEBIDA_CALIENTE, new BigDecimal("50.00"), 5, true
        ));

        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        BusinessException notFound = assertThrows(BusinessException.class, () -> productoService.buscarPorId(99L));
        assertEquals(404, notFound.getStatusCode());
    }

    @Test
    void cambiarDisponibilidadYEliminarFuncionan() {
        Producto sinStock = Producto.builder().id(3L).stock(0).disponible(false).build();
        when(productoRepository.findById(3L)).thenReturn(Optional.of(sinStock));
        assertThrows(BusinessException.class, () -> productoService.cambiarDisponibilidad(3L));

        Producto conStock = Producto.builder().id(4L).codigo("CAF-004").stock(5).disponible(true).build();
        when(productoRepository.findById(4L)).thenReturn(Optional.of(conStock));
        when(productoRepository.save(conStock)).thenReturn(conStock);

        Producto pausado = productoService.cambiarDisponibilidad(4L);
        assertFalse(pausado.getDisponible());

        productoService.eliminar(4L);
        verify(productoRepository).delete(conStock);
    }
}
