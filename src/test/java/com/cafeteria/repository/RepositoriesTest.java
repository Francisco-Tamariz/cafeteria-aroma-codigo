package com.cafeteria.repository;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.EstadoPedido;
import com.cafeteria.entity.Insumo;
import com.cafeteria.entity.Pedido;
import com.cafeteria.entity.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepositoriesTest {

    @Mock private EntityManager em;

    @InjectMocks private ProductoRepository productoRepository;
    @InjectMocks private InsumoRepository insumoRepository;
    @InjectMocks private ClienteRepository clienteRepository;
    @InjectMocks private EmpleadoRepository empleadoRepository;
    @InjectMocks private PedidoRepository pedidoRepository;

    @SuppressWarnings("unchecked")
    private <T> TypedQuery<T> mockQuery(Class<T> type) {
        TypedQuery<T> query = mock(TypedQuery.class);
        when(em.createQuery(anyString(), eq(type))).thenReturn(query);
        return query;
    }

    @Test
    void productoRepositoryOperacionesCrudYConsultas() {
        Producto nuevo = Producto.builder().codigo("CAF-1").build();
        Producto existente = Producto.builder().id(1L).codigo("CAF-1").build();

        assertTrue(productoRepository.findById(null).isEmpty());
        when(em.find(Producto.class, 1L)).thenReturn(existente);
        assertTrue(productoRepository.findById(1L).isPresent());

        TypedQuery<Producto> q = mockQuery(Producto.class);
        when(q.getResultList()).thenReturn(List.of(existente));
        when(q.setParameter(anyString(), any())).thenReturn(q);
        when(q.getResultStream()).thenReturn(Stream.of(existente));

        assertEquals(1, productoRepository.findAll().size());
        assertEquals(1, productoRepository.findDisponibles().size());
        assertEquals(1, productoRepository.findByCategoria(CategoriaProducto.BEBIDA_CALIENTE).size());
        assertTrue(productoRepository.findByCodigo("CAF-1").isPresent());

        productoRepository.save(nuevo);
        verify(em).persist(nuevo);

        when(em.merge(existente)).thenReturn(existente);
        productoRepository.save(existente);
        verify(em).merge(existente);

        when(em.contains(existente)).thenReturn(true);
        productoRepository.delete(existente);
        verify(em).remove(existente);

        when(em.contains(existente)).thenReturn(false);
        productoRepository.delete(existente);
        verify(em, times(2)).merge(existente);
    }

    @Test
    void insumoRepositoryOperacionesCrudYConsultas() {
        Insumo nuevo = Insumo.builder().codigo("INS-1").build();
        Insumo existente = Insumo.builder().id(1L).codigo("INS-1").build();

        assertTrue(insumoRepository.findById(null).isEmpty());
        when(em.find(Insumo.class, 1L)).thenReturn(existente);
        assertTrue(insumoRepository.findById(1L).isPresent());

        TypedQuery<Insumo> q = mockQuery(Insumo.class);
        when(q.getResultList()).thenReturn(List.of(existente));
        when(q.setParameter(anyString(), any())).thenReturn(q);
        when(q.getResultStream()).thenReturn(Stream.of(existente));

        assertEquals(1, insumoRepository.findAll().size());
        assertEquals(1, insumoRepository.findBajoStock().size());
        assertTrue(insumoRepository.findByCodigo("INS-1").isPresent());

        insumoRepository.save(nuevo);
        verify(em).persist(nuevo);
        when(em.merge(existente)).thenReturn(existente);
        insumoRepository.save(existente);
        when(em.contains(existente)).thenReturn(false);
        insumoRepository.delete(existente);
        verify(em).remove(existente);
    }

    @Test
    void clienteRepositoryOperacionesCrudYConsultas() {
        Cliente nuevo = Cliente.builder().correo("a@b.mx").build();
        Cliente existente = Cliente.builder().id(1L).correo("a@b.mx").build();

        assertTrue(clienteRepository.findById(null).isEmpty());
        when(em.find(Cliente.class, 1L)).thenReturn(existente);
        assertTrue(clienteRepository.findById(1L).isPresent());

        TypedQuery<Cliente> q = mockQuery(Cliente.class);
        when(q.getResultList()).thenReturn(List.of(existente));
        when(q.setParameter(anyString(), any())).thenReturn(q);
        when(q.getResultStream()).thenReturn(Stream.of(existente));

        assertEquals(1, clienteRepository.findAll().size());
        assertEquals(1, clienteRepository.findActivos().size());
        assertTrue(clienteRepository.findByCorreo("a@b.mx").isPresent());

        clienteRepository.save(nuevo);
        verify(em).persist(nuevo);
        when(em.merge(existente)).thenReturn(existente);
        clienteRepository.save(existente);
        when(em.contains(existente)).thenReturn(true);
        clienteRepository.delete(existente);
        verify(em).remove(existente);
    }

    @Test
    void empleadoRepositoryOperacionesCrudYConsultas() {
        Empleado nuevo = Empleado.builder().username("u").build();
        Empleado existente = Empleado.builder().id(1L).username("u").build();

        assertTrue(empleadoRepository.findById(null).isEmpty());
        when(em.find(Empleado.class, 1L)).thenReturn(existente);
        assertTrue(empleadoRepository.findById(1L).isPresent());

        TypedQuery<Empleado> q = mockQuery(Empleado.class);
        when(q.getResultList()).thenReturn(List.of(existente));
        when(q.setParameter(anyString(), any())).thenReturn(q);
        when(q.getResultStream())
                .thenReturn(Stream.of(existente))
                .thenReturn(Stream.of(existente));

        assertEquals(1, empleadoRepository.findAll().size());
        assertTrue(empleadoRepository.findByUsername("u").isPresent());
        assertTrue(empleadoRepository.findByCorreo("u@cafe.mx").isPresent());

        empleadoRepository.save(nuevo);
        verify(em).persist(nuevo);
        when(em.merge(existente)).thenReturn(existente);
        empleadoRepository.save(existente);
        when(em.contains(existente)).thenReturn(true);
        empleadoRepository.delete(existente);
        verify(em).remove(existente);
    }

    @Test
    void pedidoRepositoryOperacionesCrudYConsultas() {
        Pedido nuevo = Pedido.builder().folio("CAF-1").build();
        Pedido existente = Pedido.builder().id(1L).folio("CAF-1").build();

        assertTrue(pedidoRepository.findById(null).isEmpty());
        when(em.find(Pedido.class, 1L)).thenReturn(existente);
        assertTrue(pedidoRepository.findById(1L).isPresent());

        TypedQuery<Pedido> q = mockQuery(Pedido.class);
        when(q.getResultList()).thenReturn(List.of(existente));
        when(q.setParameter(anyString(), any())).thenReturn(q);
        when(q.getResultStream()).thenReturn(Stream.of(existente));

        assertEquals(1, pedidoRepository.findAll().size());
        assertEquals(1, pedidoRepository.findByEstado(EstadoPedido.PENDIENTE).size());
        assertTrue(pedidoRepository.findByFolio("CAF-1").isPresent());

        pedidoRepository.save(nuevo);
        verify(em).persist(nuevo);
        when(em.merge(existente)).thenReturn(existente);
        pedidoRepository.save(existente);
        when(em.contains(existente)).thenReturn(true);
        pedidoRepository.delete(existente);
        verify(em).remove(existente);
    }
}
