package com.cafeteria.pattern.strategy;

import com.cafeteria.entity.DetallePedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Estrategia "Combo Cafetería": aplica 12% de descuento cuando el pedido acumula 3 o más artículos.
 */
public class ComboCafeteriaStrategy implements PromocionStrategy {

    private static final int MINIMO_ARTICULOS = 3;
    private static final BigDecimal PORCENTAJE = new BigDecimal("0.12");

    @Override
    public String getCodigo() {
        return "COMBO";
    }

    @Override
    public String getDescripcion() {
        return "Combo Cafetería: 12% en 3 o más productos";
    }

    @Override
    public BigDecimal calcularDescuento(BigDecimal subtotal, List<DetallePedido> detalles) {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0
                || detalles == null || detalles.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        int totalArticulos = detalles.stream()
                .mapToInt(d -> d.getCantidad() != null ? d.getCantidad() : 0)
                .sum();
        if (totalArticulos < MINIMO_ARTICULOS) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return subtotal.multiply(PORCENTAJE).setScale(2, RoundingMode.HALF_UP);
    }
}
