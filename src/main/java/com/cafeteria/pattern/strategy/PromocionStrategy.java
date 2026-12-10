package com.cafeteria.pattern.strategy;

import com.cafeteria.entity.DetallePedido;

import java.math.BigDecimal;
import java.util.List;

/**
 * PATRÓN DE DISEÑO: STRATEGY.
 * <p>
 * Define el contrato común para calcular descuentos y promociones de cafetería
 * de forma intercambiable sin modificar la lógica central de {@code PedidoService}.
 */
public interface PromocionStrategy {

    /**
     * Código identificador persistido en la orden de venta.
     */
    String getCodigo();

    /**
     * Descripción legible de la promoción aplicada.
     */
    String getDescripcion();

    /**
     * Calcula el monto monetario de descuento aplicable sobre el pedido.
     *
     * @param subtotal subtotal bruto del pedido antes de descuentos e impuestos
     * @param detalles líneas del pedido para reglas dependientes de categoría o cantidad
     * @return monto de descuento (siempre mayor o igual a cero y menor o igual al subtotal)
     */
    BigDecimal calcularDescuento(BigDecimal subtotal, List<DetallePedido> detalles);
}
