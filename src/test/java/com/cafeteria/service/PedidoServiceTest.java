package com.cafeteria.service;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.DetallePedido;
import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.EstadoPedido;
import com.cafeteria.entity.Pedido;
import com.cafeteria.entity.Producto;
import com.cafeteria.entity.TipoMembresia;
import com.cafeteria.repository.ClienteRepository;
import com.cafeteria.repository.EmpleadoRepository;
import com.cafeteria.repository.PedidoRepository;
import com.cafeteria.repository.ProductoRepository;
import com.cafeteria.validation.BusinessException;
import org.junit.jupiter.api.BeforeEach;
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
class PedidoServiceTest {

    @Mock private PedidoRepository pedidoRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private EmpleadoRepository empleadoRepository;
    @Mock private ClienteService clienteService;

    @InjectMocks
    private PedidoService pedidoService;

    private Empleado barista;
    private Cliente clienteVip;
    private Producto latte;

    @BeforeEach
    void setUp() {
        barista = Empleado.builder().id(1L).username("barista").nombre("Carlos").build();
        clienteVip = Cliente.builder().id(10L).nombre("Diego").tipoMembresia(TipoMembresia.VIP).puntosFidelidad(300).build();
        latte = Producto.builder()
                .id(100L).codigo("CAF-003").nombre("Latte Vainilla")
                .categoria(CategoriaProducto.BEBIDA_CALIENTE)
                .precio(new BigDecimal("100.00")).stock(5).disponible(true).build();
    }

    @Test
    void registrarPedidoDescuentaStockAplicaPromocionYCalculaIvaYAcreditaPuntos() {
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(barista));
        when(clienteRepository.findById(10L)).thenReturn(Optional.of(clienteVip));
        when(productoRepository.findById(100L)).thenReturn(Optional.of(latte));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(50L);
            return p;
        });

        List<ItemPedidoRequest> items = List.of(
                ItemPedidoRequest.builder().productoId(100L).cantidad(2).notas("Sin azúcar").build()
        );

        Pedido pedido = pedidoService.registrarPedido(1L, 10L, "AUTO", items);

        // Subtotal = 200.00, Descuento VIP (20%) = 40.00, Base = 160.00, IVA (16%) = 25.60, Total = 185.60
        assertEquals(new BigDecimal("200.00"), pedido.getSubtotal());
        assertEquals(new BigDecimal("40.00"), pedido.getDescuento());
        assertEquals(new BigDecimal("25.60"), pedido.getImpuesto());
        assertEquals(new BigDecimal("185.60"), pedido.getTotal());
        assertEquals("VIP", pedido.getTipoPromocion());
        assertEquals(3, latte.getStock());
        assertTrue(latte.getDisponible());
        verify(clienteService).acumularPuntos(10L, 18);
    }

    @Test
    void registrarPedidoAgotaStockYMarcaNoDisponible() {
        latte.setStock(2);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(barista));
        when(productoRepository.findById(100L)).thenReturn(Optional.of(latte));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido pedido = pedidoService.registrarPedido(1L, null, "NINGUNA",
                List.of(ItemPedidoRequest.builder().productoId(100L).cantidad(2).build()));

        assertEquals(0, latte.getStock());
        assertFalse(latte.getDisponible());
        assertEquals(new BigDecimal("232.00"), pedido.getTotal());
        verifyNoInteractions(clienteService);
    }

    @Test
    void registrarPedidoRechazaListaVaciaStockInsuficienteYProductoInactivo() {
        assertThrows(BusinessException.class, () -> pedidoService.registrarPedido(1L, null, "AUTO", List.of()));
        assertThrows(BusinessException.class, () -> pedidoService.registrarPedido(1L, null, "AUTO", null));

        when(empleadoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> pedidoService.registrarPedido(99L, null, "AUTO",
                List.of(ItemPedidoRequest.builder().productoId(100L).cantidad(1).build())));

        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(barista));
        when(clienteRepository.findById(88L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> pedidoService.registrarPedido(1L, 88L, "AUTO",
                List.of(ItemPedidoRequest.builder().productoId(100L).cantidad(1).build())));

        when(productoRepository.findById(100L)).thenReturn(Optional.of(latte));
        assertThrows(BusinessException.class, () -> pedidoService.registrarPedido(1L, null, "NINGUNA",
                List.of(ItemPedidoRequest.builder().productoId(100L).cantidad(10).build())));

        latte.setDisponible(false);
        assertThrows(BusinessException.class, () -> pedidoService.registrarPedido(1L, null, "NINGUNA",
                List.of(ItemPedidoRequest.builder().productoId(100L).cantidad(1).build())));
    }

    @Test
    void actualizarEstadoYCancelarRestauraStock() {
        latte.setStock(0);
        latte.setDisponible(false);
        DetallePedido det = DetallePedido.builder().producto(latte).cantidad(3).subtotalLinea(new BigDecimal("300.00")).build();
        Pedido pedido = Pedido.builder().id(7L).folio("CAF-1").estado(EstadoPedido.PENDIENTE).detalles(List.of(det)).build();

        when(pedidoRepository.findById(7L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(EstadoPedido.EN_PREPARACION, pedidoService.actualizarEstado(7L, EstadoPedido.EN_PREPARACION).getEstado());
        assertEquals(EstadoPedido.CANCELADO, pedidoService.actualizarEstado(7L, EstadoPedido.CANCELADO).getEstado());
        assertEquals(3, latte.getStock());
        assertTrue(latte.getDisponible());

        // Cancelado no puede cambiar de estado ni cancelarse otra vez
        assertThrows(BusinessException.class, () -> pedidoService.actualizarEstado(7L, EstadoPedido.COMPLETADO));
        assertThrows(BusinessException.class, () -> pedidoService.cancelarPedido(7L));

        // Completado tampoco se puede cancelar
        Pedido completado = Pedido.builder().id(8L).estado(EstadoPedido.COMPLETADO).build();
        when(pedidoRepository.findById(8L)).thenReturn(Optional.of(completado));
        assertThrows(BusinessException.class, () -> pedidoService.cancelarPedido(8L));
    }

    @Test
    void previsualizacionListadosYReportesFuncionanCorrectamente() {
        DetallePedido det = DetallePedido.builder().producto(latte).cantidad(2).subtotalLinea(new BigDecimal("200.00")).build();
        when(clienteRepository.findById(10L)).thenReturn(Optional.of(clienteVip));

        Pedido preview = pedidoService.calcularPrevisualizacion(10L, "AUTO", List.of(det));
        assertEquals(new BigDecimal("185.60"), preview.getTotal());

        Pedido p1 = Pedido.builder().id(1L).estado(EstadoPedido.COMPLETADO).total(new BigDecimal("200.00"))
                .descuento(new BigDecimal("20.00")).detalles(List.of(det)).build();
        Pedido p2 = Pedido.builder().id(2L).estado(EstadoPedido.PENDIENTE).total(new BigDecimal("100.00"))
                .descuento(BigDecimal.ZERO).detalles(List.of(det)).build();
        Pedido p3 = Pedido.builder().id(3L).estado(EstadoPedido.CANCELADO).total(new BigDecimal("50.00")).build();

        when(pedidoRepository.findAll()).thenReturn(List.of(p1, p2, p3));
        when(pedidoRepository.findByEstado(EstadoPedido.COMPLETADO)).thenReturn(List.of(p1));

        assertEquals(3, pedidoService.listarPorEstado(null).size());
        assertEquals(1, pedidoService.listarPorEstado(EstadoPedido.COMPLETADO).size());

        ResumenReporte reporte = pedidoService.generarResumenReporte();
        assertEquals(3, reporte.getTotalPedidos());
        assertEquals(1, reporte.getPedidosCompletados());
        assertEquals(1, reporte.getPedidosPendientes());
        assertEquals(1, reporte.getPedidosCancelados());
        assertEquals(new BigDecimal("300.00"), reporte.getIngresosTotales());
        assertEquals(new BigDecimal("150.00"), reporte.getTicketPromedio());
        assertEquals(1, reporte.getProductosMasVendidos().size());
        assertEquals(4, reporte.getProductosMasVendidos().get(0).getUnidadesVendidas());
    }
}
