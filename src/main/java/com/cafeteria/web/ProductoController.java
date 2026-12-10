package com.cafeteria.web;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Producto;
import com.cafeteria.service.ProductoService;
import com.cafeteria.validation.BusinessException;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador MVC para el CRUD completo del catálogo de productos.
 */
@Named
@ViewScoped
@Getter
@Setter
public class ProductoController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ProductoService productoService;

    private List<Producto> productos = new ArrayList<>();
    private CategoriaProducto filtroCategoria;

    private Long editandoId;
    private String codigo;
    private String nombre;
    private String descripcion;
    private CategoriaProducto categoria = CategoriaProducto.BEBIDA_CALIENTE;
    private BigDecimal precio;
    private Integer stock = 10;
    private Boolean disponible = Boolean.TRUE;

    @PostConstruct
    public void init() {
        recargar();
    }

    public CategoriaProducto[] getCategorias() {
        return CategoriaProducto.values();
    }

    public void recargar() {
        productos = productoService.listarPorCategoria(filtroCategoria);
    }

    public void guardar() {
        try {
            if (editandoId == null) {
                productoService.crear(codigo, nombre, descripcion, categoria, precio, stock, disponible);
                addMessage(FacesMessage.SEVERITY_INFO, "Producto registrado en el catálogo.");
            } else {
                productoService.actualizar(editandoId, codigo, nombre, descripcion, categoria, precio, stock, disponible);
                addMessage(FacesMessage.SEVERITY_INFO, "Producto actualizado correctamente.");
            }
            limpiarFormulario();
            recargar();
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void editar(Producto producto) {
        this.editandoId = producto.getId();
        this.codigo = producto.getCodigo();
        this.nombre = producto.getNombre();
        this.descripcion = producto.getDescripcion();
        this.categoria = producto.getCategoria();
        this.precio = producto.getPrecio();
        this.stock = producto.getStock();
        this.disponible = producto.getDisponible();
    }

    public void alternarDisponibilidad(Long id) {
        try {
            productoService.cambiarDisponibilidad(id);
            recargar();
            addMessage(FacesMessage.SEVERITY_INFO, "Disponibilidad actualizada.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void eliminar(Long id) {
        try {
            productoService.eliminar(id);
            if (id != null && id.equals(editandoId)) {
                limpiarFormulario();
            }
            recargar();
            addMessage(FacesMessage.SEVERITY_INFO, "Producto eliminado.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void limpiarFormulario() {
        editandoId = null;
        codigo = null;
        nombre = null;
        descripcion = null;
        categoria = CategoriaProducto.BEBIDA_CALIENTE;
        precio = null;
        stock = 10;
        disponible = Boolean.TRUE;
    }

    private void addMessage(FacesMessage.Severity severity, String text) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, text, null));
        }
    }
}
