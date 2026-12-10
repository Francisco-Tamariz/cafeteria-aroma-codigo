package com.cafeteria.pattern.strategy;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.DetallePedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Estrategia "Hora Feliz": aplica 15% de descuento únicamente a bebidas (calientes o frías).
 */
public class HoraFelizStrategy implements PromocionStrategy {

    private static final BigDecimal PORCENTAJE = new BigDecimal("0.15");

    @Override
    public String getCodigo() {
        return "HORA_FELIZ";
    }

    @Override
    public String getDescripcion() {
        return "Hora Feliz: 15% en todas las bebidas";
    }

    @Override
    public BigDecimal calcularDescuento(BigDecimal subtotal, List<DetallePedido> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal totalBebidas = detalles.stream()
                .filter(d -> d.getProducto() != null && esBebida(d.getProducto().getCategoria()))
                .map(DetallePedido::getSubtotalLinea)
                .filter(v -> v != null && v.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalBebidas.multiply(PORCENTAJE).setScale(2, RoundingMode.HALF_UP);
    }

    private boolean esBebida(CategoriaProducto categoria) {
        return categoria == CategoriaProducto.BEBIDA_CALIENTE
                || categoria == CategoriaProducto.BEBIDA_FRIA;
    }
}
