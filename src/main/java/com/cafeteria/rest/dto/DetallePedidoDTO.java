package com.cafeteria.rest.dto;

import com.cafeteria.entity.DetallePedido;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO JSON para líneas de detalle dentro de un pedido.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetallePedidoDTO {

    private Long productoId;
    private String productoCodigo;
    private String productoNombre;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotalLinea;
    private String notas;

    public static DetallePedidoDTO from(DetallePedido detalle) {
        return DetallePedidoDTO.builder()
                .productoId(detalle.getProducto() != null ? detalle.getProducto().getId() : null)
                .productoCodigo(detalle.getProducto() != null ? detalle.getProducto().getCodigo() : null)
                .productoNombre(detalle.getProducto() != null ? detalle.getProducto().getNombre() : null)
                .cantidad(detalle.getCantidad())
                .precioUnitario(detalle.getPrecioUnitario())
                .subtotalLinea(detalle.getSubtotalLinea())
                .notas(detalle.getNotas())
                .build();
    }
}
