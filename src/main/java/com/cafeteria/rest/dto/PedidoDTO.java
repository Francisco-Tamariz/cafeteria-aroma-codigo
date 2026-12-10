package com.cafeteria.rest.dto;

import com.cafeteria.entity.EstadoPedido;
import com.cafeteria.entity.Pedido;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO JSON para representar un pedido completo con sus totales y detalles.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoDTO {

    private Long id;
    private String folio;
    private Long clienteId;
    private String clienteNombre;
    private Long empleadoId;
    private String empleadoNombre;
    private String fechaPedido;
    private EstadoPedido estado;
    private String tipoPromocion;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal impuesto;
    private BigDecimal total;
    private List<DetallePedidoDTO> detalles;

    public static PedidoDTO from(Pedido pedido) {
        List<DetallePedidoDTO> listaDetalles = pedido.getDetalles() == null
                ? List.of()
                : pedido.getDetalles().stream().map(DetallePedidoDTO::from).toList();

        return PedidoDTO.builder()
                .id(pedido.getId())
                .folio(pedido.getFolio())
                .clienteId(pedido.getCliente() != null ? pedido.getCliente().getId() : null)
                .clienteNombre(pedido.getCliente() != null ? pedido.getCliente().getNombre() : null)
                .empleadoId(pedido.getEmpleado() != null ? pedido.getEmpleado().getId() : null)
                .empleadoNombre(pedido.getEmpleado() != null ? pedido.getEmpleado().getNombre() : null)
                .fechaPedido(pedido.getFechaPedido() != null ? pedido.getFechaPedido().toString() : null)
                .estado(pedido.getEstado())
                .tipoPromocion(pedido.getTipoPromocion())
                .subtotal(pedido.getSubtotal())
                .descuento(pedido.getDescuento())
                .impuesto(pedido.getImpuesto())
                .total(pedido.getTotal())
                .detalles(listaDetalles)
                .build();
    }
}
