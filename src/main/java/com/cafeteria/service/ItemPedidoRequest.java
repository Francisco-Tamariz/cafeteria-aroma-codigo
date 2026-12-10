package com.cafeteria.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Objeto de entrada que describe un renglón solicitado al crear un pedido.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemPedidoRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long productoId;
    private Integer cantidad;
    private String notas;
}
