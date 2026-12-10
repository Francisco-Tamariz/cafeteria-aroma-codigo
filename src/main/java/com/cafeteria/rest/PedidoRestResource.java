package com.cafeteria.rest;

import com.cafeteria.entity.Pedido;
import com.cafeteria.rest.dto.CrearPedidoRequest;
import com.cafeteria.rest.dto.EstadoPedidoRequest;
import com.cafeteria.rest.dto.PedidoDTO;
import com.cafeteria.service.PedidoService;
import com.cafeteria.validation.BusinessException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Recurso RESTful para la gestión de pedidos de cafetería ({@code /api/pedidos}).
 */
@Path("/pedidos")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoRestResource {

    @Inject
    private PedidoService pedidoService;

    @GET
    public Response listar() {
        List<PedidoDTO> pedidos = pedidoService.listarTodos().stream()
                .map(PedidoDTO::from)
                .toList();
        return Response.ok(pedidos).build();
    }

    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        Pedido pedido = pedidoService.buscarPorId(id);
        return Response.ok(PedidoDTO.from(pedido)).build();
    }

    @POST
    public Response crear(CrearPedidoRequest request) {
        if (request == null) {
            throw new BusinessException("El cuerpo JSON del pedido es obligatorio.");
        }
        Pedido creado = pedidoService.registrarPedido(
                request.getEmpleadoId(),
                request.getClienteId(),
                request.getCodigoPromocion(),
                request.getItems()
        );
        return Response.status(Response.Status.CREATED)
                .entity(PedidoDTO.from(creado))
                .build();
    }

    @PUT
    @Path("/{id}/estado")
    public Response actualizarEstado(@PathParam("id") Long id, EstadoPedidoRequest request) {
        if (request == null || request.getEstado() == null) {
            throw new BusinessException("El campo 'estado' es obligatorio.");
        }
        Pedido actualizado = pedidoService.actualizarEstado(id, request.getEstado());
        return Response.ok(PedidoDTO.from(actualizado)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response cancelar(@PathParam("id") Long id) {
        Pedido cancelado = pedidoService.cancelarPedido(id);
        return Response.ok(PedidoDTO.from(cancelado)).build();
    }
}
