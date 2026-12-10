package com.cafeteria.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen ejecutivo de ventas e inventario para el módulo de reportes.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenReporte implements Serializable {

    private static final long serialVersionUID = 1L;

    private long totalPedidos;
    private long pedidosCompletados;
    private long pedidosPendientes;
    private long pedidosCancelados;
    private BigDecimal ingresosTotales;
    private BigDecimal totalDescuentos;
    private BigDecimal ticketPromedio;
    private List<ProductoVendidoDTO> productosMasVendidos;
}
