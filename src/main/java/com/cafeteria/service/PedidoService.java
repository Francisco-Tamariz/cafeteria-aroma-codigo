package com.cafeteria.service;

import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.DetallePedido;
import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.EstadoPedido;
import com.cafeteria.entity.Pedido;
import com.cafeteria.entity.Producto;
import com.cafeteria.pattern.factory.PromocionStrategyFactory;
import com.cafeteria.pattern.singleton.CafeteriaConfig;
import com.cafeteria.pattern.strategy.PromocionStrategy;
import com.cafeteria.repository.ClienteRepository;
import com.cafeteria.repository.EmpleadoRepository;
import com.cafeteria.repository.PedidoRepository;
import com.cafeteria.repository.ProductoRepository;
import com.cafeteria.validation.BusinessException;
import com.cafeteria.validation.ValidationUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio central de pedidos y ventas de la cafetería.
 * <p>
 * Coordina reglas de negocio transaccionales:
 * <ul>
 *     <li>Validación de disponibilidad y existencias de productos.</li>
 *     <li>Descuento automático de stock en cada venta y reposición al cancelar.</li>
 *     <li>Cálculo de subtotal, promoción (Strategy + Factory), IVA (Singleton) y total.</li>
 *     <li>Acumulación de puntos de fidelidad para clientes registrados.</li>
 * </ul>
 */
@ApplicationScoped
@Slf4j
public class PedidoService {

    @Inject
    private PedidoRepository pedidoRepository;

    @Inject
    private ProductoRepository productoRepository;

    @Inject
    private ClienteRepository clienteRepository;

    @Inject
    private EmpleadoRepository empleadoRepository;

    @Inject
    private ClienteService clienteService;

    public PedidoService() {
        // Constructor requerido por CDI.
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public List<Pedido> listarPorEstado(EstadoPedido estado) {
        if (estado == null) {
            return listarTodos();
        }
        return pedidoRepository.findByEstado(estado);
    }

    public Pedido buscarPorId(Long id) {
        ValidationUtils.requireNotNull(id, "id");
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Pedido no encontrado con ID " + id, 404));
    }

    /**
     * Registra un pedido completo dentro de una transacción JTA:
     * valida stock, descuenta existencias, calcula montos y acredita puntos de fidelidad.
     */
    @Transactional
    public Pedido registrarPedido(Long empleadoId, Long clienteId, String codigoPromocion,
                                  List<ItemPedidoRequest> items) {
        ValidationUtils.requireNotNull(empleadoId, "empleado");
        if (items == null || items.isEmpty()) {
            throw new BusinessException("El pedido debe incluir al menos un producto.");
        }

        Empleado empleado = empleadoRepository.findById(empleadoId)
                .orElseThrow(() -> new BusinessException("Empleado no encontrado con ID " + empleadoId, 404));

        Cliente cliente = resolverCliente(clienteId);
        List<DetallePedido> detalles = construirYDescontarDetalles(items);
        BigDecimal subtotal = calcularSubtotal(detalles);

        PromocionStrategy estrategia = PromocionStrategyFactory.crear(codigoPromocion, cliente);
        BigDecimal descuento = limitarDescuento(estrategia.calcularDescuento(subtotal, detalles), subtotal);

        CafeteriaConfig config = CafeteriaConfig.getInstance();
        BigDecimal baseGravable = subtotal.subtract(descuento).max(BigDecimal.ZERO);
        BigDecimal impuesto = baseGravable.multiply(config.getTasaIva()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = baseGravable.add(impuesto).setScale(2, RoundingMode.HALF_UP);

        Pedido pedido = Pedido.builder()
                .folio(config.generarFolio())
                .cliente(cliente)
                .empleado(empleado)
                .estado(EstadoPedido.PENDIENTE)
                .tipoPromocion(estrategia.getCodigo())
                .subtotal(subtotal)
                .descuento(descuento)
                .impuesto(impuesto)
                .total(total)
                .detalles(new ArrayList<>())
                .build();

        for (DetallePedido detalle : detalles) {
            pedido.agregarDetalle(detalle);
        }

        Pedido guardado = pedidoRepository.save(pedido);
        acreditarPuntosSiAplica(cliente, total, config);

        log.info("Pedido registrado. folio={}, empleado={}, total={}",
                guardado.getFolio(), empleado.getUsername(), guardado.getTotal());
        return guardado;
    }

    /**
     * Actualiza el estado operativo de un pedido (PENDIENTE -> EN_PREPARACION -> COMPLETADO).
     */
    @Transactional
    public Pedido actualizarEstado(Long pedidoId, EstadoPedido nuevoEstado) {
        ValidationUtils.requireNotNull(nuevoEstado, "estado");
        Pedido pedido = buscarPorId(pedidoId);

        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new BusinessException("No se puede cambiar el estado de un pedido cancelado.");
        }
        if (nuevoEstado == EstadoPedido.CANCELADO) {
            return cancelarPedido(pedidoId);
        }

        pedido.setEstado(nuevoEstado);
        Pedido actualizado = pedidoRepository.save(pedido);
        log.info("Estado de pedido actualizado. id={}, estado={}", pedidoId, nuevoEstado);
        return actualizado;
    }

    /**
     * Cancela un pedido activo y repone automáticamente el stock de cada producto vendido.
     */
    @Transactional
    public Pedido cancelarPedido(Long pedidoId) {
        Pedido pedido = buscarPorId(pedidoId);
        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new BusinessException("El pedido ya se encontraba cancelado.");
        }
        if (pedido.getEstado() == EstadoPedido.COMPLETADO) {
            throw new BusinessException("No se puede cancelar un pedido que ya fue completado.");
        }

        if (pedido.getDetalles() != null) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                Producto producto = detalle.getProducto();
                if (producto != null) {
                    int nuevoStock = (producto.getStock() != null ? producto.getStock() : 0) + detalle.getCantidad();
                    producto.setStock(nuevoStock);
                    producto.setDisponible(Boolean.TRUE);
                    productoRepository.save(producto);
                }
            }
        }

        pedido.setEstado(EstadoPedido.CANCELADO);
        Pedido cancelado = pedidoRepository.save(pedido);
        log.info("Pedido cancelado y stock restaurado. folio={}", cancelado.getFolio());
        return cancelado;
    }

    /**
     * Calcula una vista previa de montos (subtotal, descuento, IVA y total) sin persistir cambios.
     */
    public Pedido calcularPrevisualizacion(Long clienteId, String codigoPromocion, List<DetallePedido> detalles) {
        BigDecimal subtotal = calcularSubtotal(detalles);
        Cliente cliente = clienteId != null ? clienteRepository.findById(clienteId).orElse(null) : null;
        PromocionStrategy estrategia = PromocionStrategyFactory.crear(codigoPromocion, cliente);
        BigDecimal descuento = limitarDescuento(estrategia.calcularDescuento(subtotal, detalles), subtotal);
        BigDecimal baseGravable = subtotal.subtract(descuento).max(BigDecimal.ZERO);
        BigDecimal impuesto = baseGravable.multiply(CafeteriaConfig.getInstance().getTasaIva())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = baseGravable.add(impuesto).setScale(2, RoundingMode.HALF_UP);

        return Pedido.builder()
                .tipoPromocion(estrategia.getCodigo())
                .subtotal(subtotal)
                .descuento(descuento)
                .impuesto(impuesto)
                .total(total)
                .build();
    }

    /**
     * Genera indicadores ejecutivos de ventas y ranking de productos más vendidos.
     */
    public ResumenReporte generarResumenReporte() {
        List<Pedido> todos = pedidoRepository.findAll();

        long completados = 0;
        long pendientes = 0;
        long cancelados = 0;
        BigDecimal ingresos = BigDecimal.ZERO;
        BigDecimal descuentos = BigDecimal.ZERO;
        Map<String, ProductoVendidoDTO> acumuladoProductos = new HashMap<>();

        for (Pedido pedido : todos) {
            if (pedido.getEstado() == EstadoPedido.CANCELADO) {
                cancelados++;
                continue;
            }
            if (pedido.getEstado() == EstadoPedido.COMPLETADO) {
                completados++;
            } else {
                pendientes++;
            }
            ingresos = ingresos.add(pedido.getTotal() != null ? pedido.getTotal() : BigDecimal.ZERO);
            descuentos = descuentos.add(pedido.getDescuento() != null ? pedido.getDescuento() : BigDecimal.ZERO);
            acumularDetallesProducto(pedido, acumuladoProductos);
        }

        long pedidosValidos = completados + pendientes;
        BigDecimal ticketPromedio = pedidosValidos > 0
                ? ingresos.divide(BigDecimal.valueOf(pedidosValidos), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        List<ProductoVendidoDTO> topProductos = acumuladoProductos.values().stream()
                .sorted(Comparator.comparingInt(ProductoVendidoDTO::getUnidadesVendidas).reversed())
                .limit(5)
                .toList();

        return ResumenReporte.builder()
                .totalPedidos(todos.size())
                .pedidosCompletados(completados)
                .pedidosPendientes(pendientes)
                .pedidosCancelados(cancelados)
                .ingresosTotales(ingresos.setScale(2, RoundingMode.HALF_UP))
                .totalDescuentos(descuentos.setScale(2, RoundingMode.HALF_UP))
                .ticketPromedio(ticketPromedio)
                .productosMasVendidos(topProductos)
                .build();
    }

    private Cliente resolverCliente(Long clienteId) {
        if (clienteId == null) {
            return null;
        }
        return clienteRepository.findById(clienteId)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado con ID " + clienteId, 404));
    }

    private List<DetallePedido> construirYDescontarDetalles(List<ItemPedidoRequest> items) {
        List<DetallePedido> detalles = new ArrayList<>();
        for (ItemPedidoRequest item : items) {
            ValidationUtils.requireNotNull(item.getProductoId(), "producto");
            int cantidad = ValidationUtils.requirePositiveInt(item.getCantidad(), "cantidad");

            Producto producto = productoRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new BusinessException(
                            "Producto no encontrado con ID " + item.getProductoId(), 404));

            if (!producto.estaDisponibleParaVenta()) {
                throw new BusinessException("El producto '" + producto.getNombre() + "' no está disponible para venta.");
            }
            if (producto.getStock() < cantidad) {
                throw new BusinessException(
                        "Stock insuficiente para '" + producto.getNombre()
                                + "'. Disponible: " + producto.getStock() + ", solicitado: " + cantidad
                );
            }

            int stockRestante = producto.getStock() - cantidad;
            producto.setStock(stockRestante);
            if (stockRestante == 0) {
                producto.setDisponible(Boolean.FALSE);
            }
            productoRepository.save(producto);

            BigDecimal subtotalLinea = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(cantidad))
                    .setScale(2, RoundingMode.HALF_UP);

            detalles.add(DetallePedido.builder()
                    .producto(producto)
                    .cantidad(cantidad)
                    .precioUnitario(producto.getPrecio())
                    .subtotalLinea(subtotalLinea)
                    .notas(ValidationUtils.optionalText(item.getNotas(), "notas", 250))
                    .build());
        }
        return detalles;
    }

    private BigDecimal calcularSubtotal(List<DetallePedido> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return detalles.stream()
                .map(DetallePedido::getSubtotalLinea)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal limitarDescuento(BigDecimal descuento, BigDecimal subtotal) {
        if (descuento == null || descuento.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return descuento.min(subtotal).setScale(2, RoundingMode.HALF_UP);
    }

    private void acreditarPuntosSiAplica(Cliente cliente, BigDecimal total, CafeteriaConfig config) {
        if (cliente == null || cliente.getId() == null) {
            return;
        }
        int puntos = total.divide(config.getPesosPorPunto(), 0, RoundingMode.FLOOR).intValue();
        if (puntos > 0) {
            clienteService.acumularPuntos(cliente.getId(), puntos);
        }
    }

    private void acumularDetallesProducto(Pedido pedido, Map<String, ProductoVendidoDTO> acumulado) {
        if (pedido.getDetalles() == null) {
            return;
        }
        for (DetallePedido detalle : pedido.getDetalles()) {
            if (detalle.getProducto() == null) {
                continue;
            }
            String codigo = detalle.getProducto().getCodigo();
            BigDecimal ingresoLinea = detalle.getSubtotalLinea() != null ? detalle.getSubtotalLinea() : BigDecimal.ZERO;
            acumulado.merge(
                    codigo,
                    ProductoVendidoDTO.builder()
                            .codigo(codigo)
                            .nombre(detalle.getProducto().getNombre())
                            .unidadesVendidas(detalle.getCantidad())
                            .ingresosGenerados(ingresoLinea)
                            .build(),
                    (actual, nuevo) -> {
                        actual.setUnidadesVendidas(actual.getUnidadesVendidas() + nuevo.getUnidadesVendidas());
                        actual.setIngresosGenerados(actual.getIngresosGenerados().add(nuevo.getIngresosGenerados()));
                        return actual;
                    }
            );
        }
    }
}
