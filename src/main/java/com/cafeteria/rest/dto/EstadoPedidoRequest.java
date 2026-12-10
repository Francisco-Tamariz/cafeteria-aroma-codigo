package com.cafeteria.rest.dto;

import com.cafeteria.entity.EstadoPedido;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Carga útil JSON para actualizar el estado de un pedido vía {@code PUT /api/pedidos/{id}/estado}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadoPedidoRequest {
    private EstadoPedido estado;
}
