package com.cafeteria.web;

import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.DetallePedido;
import com.cafeteria.entity.EstadoPedido;
import com.cafeteria.entity.Pedido;
import com.cafeteria.entity.Producto;
import com.cafeteria.pattern.factory.PromocionStrategyFactory;
import com.cafeteria.service.ClienteService;
import com.cafeteria.service.ItemPedidoRequest;
import com.cafeteria.service.PedidoService;
import com.cafeteria.service.ProductoService;
import com.cafeteria.validation.BusinessException;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador MVC del Punto de Venta (POS) y gestión de pedidos.
 */
@Named
@ViewScoped
@Getter
@Setter
public class PosController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private PedidoService pedidoService;

    @Inject
    private ProductoService productoService;

    @Inject
    private ClienteService clienteService;

    @Inject
    private SessionController sessionController;

    private List<Producto> productosDisponibles = new ArrayList<>();
    private List<Cliente> clientesActivos = new ArrayList<>();
    private List<Pedido> pedidosRecientes = new ArrayList<>();
    private List<DetallePedido> carrito = new ArrayList<>();

    private Long productoSeleccionadoId;
    private Integer cantidadSeleccionada = 1;
    private String notasItem;

    private Long clienteSeleccionadoId;
    private String codigoPromocion = "AUTO";

    private Pedido vistaPrevia;

    @PostConstruct
    public void init() {
        recargarDatos();
        recalcularVistaPrevia();
    }

    public List<String> getPromocionesDisponibles() {
        return PromocionStrategyFactory.codigosDisponibles();
    }

    public void agregarAlCarrito() {
        if (productoSeleccionadoId == null) {
            addMessage(FacesMessage.SEVERITY_WARN, "Selecciona un producto antes de agregar.");
            return;
        }
        if (cantidadSeleccionada == null || cantidadSeleccionada <= 0) {
            addMessage(FacesMessage.SEVERITY_WARN, "La cantidad debe ser mayor a cero.");
            return;
        }

        try {
            Producto producto = productoService.buscarPorId(productoSeleccionadoId);
            int cantidadAcumulada = cantidadEnCarrito(producto.getId()) + cantidadSeleccionada;
            if (producto.getStock() < cantidadAcumulada) {
                addMessage(FacesMessage.SEVERITY_ERROR,
                        "Stock insuficiente para " + producto.getNombre() + " (disponible: " + producto.getStock() + ").");
                return;
            }

            BigDecimal subtotalLinea = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(cantidadSeleccionada))
                    .setScale(2, RoundingMode.HALF_UP);

            carrito.add(DetallePedido.builder()
                    .producto(producto)
                    .cantidad(cantidadSeleccionada)
                    .precioUnitario(producto.getPrecio())
                    .subtotalLinea(subtotalLinea)
                    .notas(notasItem != null && !notasItem.isBlank() ? notasItem.trim() : null)
                    .build());

            cantidadSeleccionada = 1;
            notasItem = null;
            recalcularVistaPrevia();
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void quitarDelCarrito(DetallePedido item) {
        carrito.remove(item);
        recalcularVistaPrevia();
    }

    public void limpiarCarrito() {
        carrito.clear();
        recalcularVistaPrevia();
    }

    public void recalcularVistaPrevia() {
        vistaPrevia = pedidoService.calcularPrevisualizacion(clienteSeleccionadoId, codigoPromocion, carrito);
    }

    public void confirmarPedido() {
        if (carrito.isEmpty()) {
            addMessage(FacesMessage.SEVERITY_WARN, "Agrega al menos un producto al carrito.");
            return;
        }
        if (!sessionController.isLoggedIn()) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Debes iniciar sesión para registrar un pedido.");
            return;
        }

        List<ItemPedidoRequest> items = carrito.stream()
                .map(d -> ItemPedidoRequest.builder()
                        .productoId(d.getProducto().getId())
                        .cantidad(d.getCantidad())
                        .notas(d.getNotas())
                        .build())
                .toList();

        try {
            Pedido creado = pedidoService.registrarPedido(
                    sessionController.getCurrentUser().getId(),
                    clienteSeleccionadoId,
                    codigoPromocion,
                    items
            );
            carrito.clear();
            clienteSeleccionadoId = null;
            codigoPromocion = "AUTO";
            recargarDatos();
            recalcularVistaPrevia();
            addMessage(FacesMessage.SEVERITY_INFO,
                    "Pedido " + creado.getFolio() + " registrado por $" + creado.getTotal() + " MXN.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void marcarEnPreparacion(Long pedidoId) {
        cambiarEstado(pedidoId, EstadoPedido.EN_PREPARACION, "Pedido marcado en preparación.");
    }

    public void marcarCompletado(Long pedidoId) {
        cambiarEstado(pedidoId, EstadoPedido.COMPLETADO, "Pedido completado correctamente.");
    }

    public void cancelarPedido(Long pedidoId) {
        try {
            pedidoService.cancelarPedido(pedidoId);
            recargarDatos();
            addMessage(FacesMessage.SEVERITY_INFO, "Pedido cancelado y stock restaurado.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    private void cambiarEstado(Long pedidoId, EstadoPedido estado, String mensajeExito) {
        try {
            pedidoService.actualizarEstado(pedidoId, estado);
            recargarDatos();
            addMessage(FacesMessage.SEVERITY_INFO, mensajeExito);
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    private int cantidadEnCarrito(Long productoId) {
        return carrito.stream()
                .filter(d -> d.getProducto() != null && productoId.equals(d.getProducto().getId()))
                .mapToInt(DetallePedido::getCantidad)
                .sum();
    }

    private void recargarDatos() {
        productosDisponibles = productoService.listarDisponibles();
        clientesActivos = clienteService.listarActivos();
        pedidosRecientes = pedidoService.listarTodos();
    }

    private void addMessage(FacesMessage.Severity severity, String text) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, text, null));
        }
    }
}
