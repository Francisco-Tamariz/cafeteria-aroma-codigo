package com.cafeteria.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Proyección de reporte para productos más vendidos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoVendidoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String codigo;
    private String nombre;
    private int unidadesVendidas;
    private BigDecimal ingresosGenerados;
}
