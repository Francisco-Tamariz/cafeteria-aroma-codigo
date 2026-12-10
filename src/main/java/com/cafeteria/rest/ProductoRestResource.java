package com.cafeteria.rest;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Producto;
import com.cafeteria.rest.dto.ProductoDTO;
import com.cafeteria.service.ProductoService;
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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Recurso RESTful para el catálogo de productos de la cafetería ({@code /api/productos}).
 */
@Path("/productos")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoRestResource {

    @Inject
    private ProductoService productoService;

    @GET
    public Response listar(@QueryParam("categoria") String categoria,
                           @QueryParam("soloDisponibles") Boolean soloDisponibles) {
        List<Producto> lista;
        if (Boolean.TRUE.equals(soloDisponibles)) {
            lista = productoService.listarDisponibles();
        } else if (categoria != null && !categoria.isBlank()) {
            lista = productoService.listarPorCategoria(parseCategoria(categoria));
        } else {
            lista = productoService.listarTodos();
        }
        List<ProductoDTO> dtos = lista.stream().map(ProductoDTO::from).toList();
        return Response.ok(dtos).build();
    }

    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        Producto producto = productoService.buscarPorId(id);
        return Response.ok(ProductoDTO.from(producto)).build();
    }

    @POST
    public Response crear(ProductoDTO dto) {
        if (dto == null) {
            throw new BusinessException("El cuerpo JSON del producto es obligatorio.");
        }
        Producto creado = productoService.crear(
                dto.getCodigo(),
                dto.getNombre(),
                dto.getDescripcion(),
                dto.getCategoria(),
                dto.getPrecio(),
                dto.getStock(),
                dto.getDisponible()
        );
        return Response.status(Response.Status.CREATED)
                .entity(ProductoDTO.from(creado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, ProductoDTO dto) {
        if (dto == null) {
            throw new BusinessException("El cuerpo JSON del producto es obligatorio.");
        }
        Producto actualizado = productoService.actualizar(
                id,
                dto.getCodigo(),
                dto.getNombre(),
                dto.getDescripcion(),
                dto.getCategoria(),
                dto.getPrecio(),
                dto.getStock(),
                dto.getDisponible()
        );
        return Response.ok(ProductoDTO.from(actualizado)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        productoService.eliminar(id);
        return Response.noContent().build();
    }

    private CategoriaProducto parseCategoria(String valor) {
        try {
            return CategoriaProducto.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Categoría inválida: " + valor);
        }
    }
}
