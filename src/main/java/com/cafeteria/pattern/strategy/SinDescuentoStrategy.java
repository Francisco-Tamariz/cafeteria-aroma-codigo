package com.cafeteria.pattern.strategy;

import com.cafeteria.entity.DetallePedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Estrategia por defecto: precio regular sin descuento (0%).
 */
public class SinDescuentoStrategy implements PromocionStrategy {

    @Override
    public String getCodigo() {
        return "NINGUNA";
    }

    @Override
    public String getDescripcion() {
        return "Tarifa regular sin descuento";
    }

    @Override
    public BigDecimal calcularDescuento(BigDecimal subtotal, List<DetallePedido> detalles) {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
