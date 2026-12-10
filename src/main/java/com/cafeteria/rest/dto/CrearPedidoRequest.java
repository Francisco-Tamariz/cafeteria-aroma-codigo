package com.cafeteria.rest.dto;

import com.cafeteria.service.ItemPedidoRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Carga útil JSON para registrar un nuevo pedido vía {@code POST /api/pedidos}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrearPedidoRequest {

    private Long empleadoId;
    private Long clienteId;
    private String codigoPromocion;
    private List<ItemPedidoRequest> items;
}
