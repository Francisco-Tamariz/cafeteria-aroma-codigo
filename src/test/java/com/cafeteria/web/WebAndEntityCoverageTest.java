package com.cafeteria.web;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.DetallePedido;
import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.EstadoPedido;
import com.cafeteria.entity.Insumo;
import com.cafeteria.entity.Pedido;
import com.cafeteria.entity.Producto;
import com.cafeteria.entity.RolEmpleado;
import com.cafeteria.entity.TipoMembresia;
import com.cafeteria.entity.UnidadMedida;
import com.cafeteria.service.AuthService;
import com.cafeteria.service.ClienteService;
import com.cafeteria.service.EmpleadoService;
import com.cafeteria.service.InsumoService;
import com.cafeteria.service.PedidoService;
import com.cafeteria.service.ProductoService;
import com.cafeteria.service.ResumenReporte;
import com.cafeteria.validation.BusinessException;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.Flash;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebAndEntityCoverageTest {

    @Mock private AuthService authService;
    @Mock private SessionController sessionController;
    @Mock private ProductoService productoService;
    @Mock private InsumoService insumoService;
    @Mock private ClienteService clienteService;
    @Mock private EmpleadoService empleadoService;
    @Mock private PedidoService pedidoService;

    @InjectMocks private LoginController loginController;
    @InjectMocks private RegisterController registerController;
    @InjectMocks private ProductoController productoController;
    @InjectMocks private InventarioController inventarioController;
    @InjectMocks private ClienteController clienteController;
    @InjectMocks private EmpleadoController empleadoController;
    @InjectMocks private PosController posController;
    @InjectMocks private ReporteController reporteController;

    @Test
    void loginYRegisterControllersManejanExitoYErrores() {
        FacesContext faces = mock(FacesContext.class);
        ExternalContext ext = mock(ExternalContext.class);
        Flash flash = mock(Flash.class);
        when(faces.getExternalContext()).thenReturn(ext);
        when(ext.getFlash()).thenReturn(flash);

        Empleado emp = Empleado.builder().id(1L).username("admin").nombre("Ana").rol(RolEmpleado.ADMIN).build();
        when(authService.autenticar("admin", "password")).thenReturn(emp);
        when(authService.autenticar("admin", "bad")).thenThrow(new BusinessException("Error", 401));
        when(authService.registrar(any(), any(), any(), any(), any(), any(), any())).thenReturn(emp);

        try (MockedStatic<FacesContext> mocked = mockStatic(FacesContext.class)) {
            mocked.when(FacesContext::getCurrentInstance).thenReturn(faces);

            loginController.setUsername("admin");
            loginController.setPassword("password");
            assertEquals("/pos.xhtml?faces-redirect=true", loginController.login());

            loginController.setPassword("bad");
            assertNull(loginController.login());

            registerController.setUsername("nuevo");
            registerController.setPassword("Clave123");
            registerController.setNombre("Nuevo");
            registerController.setCorreo("nuevo@cafe.mx");
            registerController.setTelefono("5512345678");
            registerController.setTurno("MATUTINO");
            assertEquals("/login.xhtml?faces-redirect=true", registerController.registrar());

            when(authService.registrar(any(), any(), any(), any(), any(), any(), any()))
                    .thenThrow(new BusinessException("Duplicado", 409));
            assertNull(registerController.registrar());
        }
    }

    @Test
    void productoInventarioClienteEmpleadoControllersOperanCrud() {
        FacesContext faces = mock(FacesContext.class);
        Producto prod = Producto.builder()
                .id(1L).codigo("CAF-001").nombre("Espresso").categoria(CategoriaProducto.BEBIDA_CALIENTE)
                .precio(new BigDecimal("45.00")).stock(10).disponible(true).build();
        Insumo ins = Insumo.builder()
                .id(1L).codigo("INS-001").nombre("Café").unidadMedida(UnidadMedida.KILOGRAMOS)
                .stockActual(new BigDecimal("5")).stockMinimo(new BigDecimal("2"))
                .costoUnitario(new BigDecimal("300")).proveedor("Sur").build();
        Cliente cli = Cliente.builder()
                .id(1L).nombre("Diego").correo("d@cafe.mx").telefono("5512345678")
                .tipoMembresia(TipoMembresia.VIP).puntosFidelidad(300).activo(true).build();
        Empleado emp = Empleado.builder()
                .id(1L).username("barista").nombre("Carlos").correo("c@cafe.mx").telefono("5512345678")
                .rol(RolEmpleado.BARISTA).turno("MATUTINO").activo(true).build();

        when(productoService.listarPorCategoria(any())).thenReturn(List.of(prod));
        when(insumoService.listarTodos()).thenReturn(List.of(ins));
        when(insumoService.listarBajoStock()).thenReturn(List.of());
        when(clienteService.listarTodos()).thenReturn(List.of(cli));
        when(empleadoService.listarTodos()).thenReturn(List.of(emp));

        try (MockedStatic<FacesContext> mocked = mockStatic(FacesContext.class)) {
            mocked.when(FacesContext::getCurrentInstance).thenReturn(faces);

            // ProductoController
            productoController.init();
            assertEquals(5, productoController.getCategorias().length);
            productoController.guardar();
            productoController.editar(prod);
            productoController.guardar();
            productoController.alternarDisponibilidad(1L);
            productoController.eliminar(1L);

            // InventarioController
            inventarioController.init();
            assertEquals(5, inventarioController.getUnidadesMedida().length);
            inventarioController.guardar();
            inventarioController.editar(ins);
            inventarioController.guardar();
            inventarioController.setInsumoMovimientoId(1L);
            inventarioController.setCantidadMovimiento(BigDecimal.ONE);
            inventarioController.registrarEntrada();
            inventarioController.registrarConsumo();
            inventarioController.eliminar(1L);

            // ClienteController
            clienteController.init();
            assertEquals(3, clienteController.getTiposMembresia().length);
            clienteController.guardar();
            clienteController.editar(cli);
            clienteController.guardar();
            clienteController.eliminar(1L);

            // EmpleadoController
            empleadoController.init();
            assertEquals(3, empleadoController.getRoles().length);
            empleadoController.guardar();
            empleadoController.editar(emp);
            empleadoController.guardar();
            empleadoController.eliminar(1L);
        }
    }

    @Test
    void posYReporteControllersEjecutanFlujoCompleto() {
        FacesContext faces = mock(FacesContext.class);
        Producto prod = Producto.builder()
                .id(1L).codigo("CAF-001").nombre("Espresso").categoria(CategoriaProducto.BEBIDA_CALIENTE)
                .precio(new BigDecimal("50.00")).stock(10).disponible(true).build();
        Pedido preview = Pedido.builder()
                .folio("CAF-1").tipoPromocion("NINGUNA").subtotal(new BigDecimal("50.00"))
                .descuento(BigDecimal.ZERO).impuesto(new BigDecimal("8.00")).total(new BigDecimal("58.00"))
                .estado(EstadoPedido.PENDIENTE).build();

        when(productoService.listarDisponibles()).thenReturn(List.of(prod));
        when(clienteService.listarActivos()).thenReturn(List.of());
        when(pedidoService.listarTodos()).thenReturn(List.of(preview));
        when(pedidoService.calcularPrevisualizacion(any(), any(), any())).thenReturn(preview);
        when(productoService.buscarPorId(1L)).thenReturn(prod);
        when(sessionController.isLoggedIn()).thenReturn(true);
        when(sessionController.getCurrentUser()).thenReturn(new SessionUser(1L, "admin", "Ana", RolEmpleado.ADMIN));
        when(pedidoService.registrarPedido(any(), any(), any(), any())).thenReturn(preview);
        when(pedidoService.generarResumenReporte()).thenReturn(ResumenReporte.builder()
                .totalPedidos(1).ingresosTotales(new BigDecimal("58.00")).productosMasVendidos(List.of()).build());
        when(insumoService.listarBajoStock()).thenReturn(List.of());

        try (MockedStatic<FacesContext> mocked = mockStatic(FacesContext.class)) {
            mocked.when(FacesContext::getCurrentInstance).thenReturn(faces);

            posController.init();
            assertEquals(6, posController.getPromocionesDisponibles().size());

            // Validación carrito vacío y producto nulo
            posController.agregarAlCarrito();
            posController.confirmarPedido();

            // Agregar al carrito y exceder stock
            posController.setProductoSeleccionadoId(1L);
            posController.setCantidadSeleccionada(20);
            posController.agregarAlCarrito();
            assertTrue(posController.getCarrito().isEmpty());

            // Agregar válido, quitar y volver a agregar para confirmar
            posController.setCantidadSeleccionada(2);
            posController.setNotasItem("Sin azúcar");
            posController.agregarAlCarrito();
            assertEquals(1, posController.getCarrito().size());
            DetallePedido added = posController.getCarrito().get(0);
            posController.quitarDelCarrito(added);
            assertTrue(posController.getCarrito().isEmpty());

            posController.setCantidadSeleccionada(1);
            posController.agregarAlCarrito();
            posController.confirmarPedido();
            assertTrue(posController.getCarrito().isEmpty());

            posController.limpiarCarrito();
            posController.marcarEnPreparacion(1L);
            posController.marcarCompletado(1L);
            posController.cancelarPedido(1L);

            reporteController.init();
            assertEquals(1, reporteController.getTotalProductosActivos());
            assertNotNull(reporteController.getNombreCafeteria());
            assertEquals("MXN", reporteController.getMoneda());
        }
    }
}
