package com.cafeteria.pattern.strategy;

import com.cafeteria.entity.DetallePedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Estrategia de descuento del 10% para clientes con membresía FRECUENTE.
 */
public class ClienteFrecuenteStrategy implements PromocionStrategy {

    private static final BigDecimal PORCENTAJE = new BigDecimal("0.10");

    @Override
    public String getCodigo() {
        return "FRECUENTE";
    }

    @Override
    public String getDescripcion() {
        return "Descuento Cliente Frecuente (10%)";
    }

    @Override
    public BigDecimal calcularDescuento(BigDecimal subtotal, List<DetallePedido> detalles) {
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return subtotal.multiply(PORCENTAJE).setScale(2, RoundingMode.HALF_UP);
    }
}
