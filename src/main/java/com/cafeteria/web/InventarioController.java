package com.cafeteria.web;

import com.cafeteria.entity.Insumo;
import com.cafeteria.entity.UnidadMedida;
import com.cafeteria.service.InsumoService;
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
 * Controlador MVC para la administración del inventario de insumos y alertas de bajo stock.
 */
@Named
@ViewScoped
@Getter
@Setter
public class InventarioController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private InsumoService insumoService;

    private List<Insumo> insumos = new ArrayList<>();
    private List<Insumo> alertasBajoStock = new ArrayList<>();

    private Long editandoId;
    private String codigo;
    private String nombre;
    private UnidadMedida unidadMedida = UnidadMedida.KILOGRAMOS;
    private BigDecimal stockActual;
    private BigDecimal stockMinimo;
    private BigDecimal costoUnitario;
    private String proveedor;

    private Long insumoMovimientoId;
    private BigDecimal cantidadMovimiento = BigDecimal.ONE;

    @PostConstruct
    public void init() {
        recargar();
    }

    public UnidadMedida[] getUnidadesMedida() {
        return UnidadMedida.values();
    }

    public void recargar() {
        insumos = insumoService.listarTodos();
        alertasBajoStock = insumoService.listarBajoStock();
    }

    public void guardar() {
        try {
            if (editandoId == null) {
                insumoService.crear(codigo, nombre, unidadMedida, stockActual, stockMinimo, costoUnitario, proveedor);
                addMessage(FacesMessage.SEVERITY_INFO, "Insumo registrado correctamente.");
            } else {
                insumoService.actualizar(editandoId, codigo, nombre, unidadMedida, stockActual, stockMinimo, costoUnitario, proveedor);
                addMessage(FacesMessage.SEVERITY_INFO, "Insumo actualizado correctamente.");
            }
            limpiarFormulario();
            recargar();
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void editar(Insumo insumo) {
        this.editandoId = insumo.getId();
        this.codigo = insumo.getCodigo();
        this.nombre = insumo.getNombre();
        this.unidadMedida = insumo.getUnidadMedida();
        this.stockActual = insumo.getStockActual();
        this.stockMinimo = insumo.getStockMinimo();
        this.costoUnitario = insumo.getCostoUnitario();
        this.proveedor = insumo.getProveedor();
    }

    public void registrarEntrada() {
        try {
            insumoService.registrarEntrada(insumoMovimientoId, cantidadMovimiento);
            recargar();
            addMessage(FacesMessage.SEVERITY_INFO, "Entrada de inventario registrada.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void registrarConsumo() {
        try {
            insumoService.registrarConsumo(insumoMovimientoId, cantidadMovimiento);
            recargar();
            addMessage(FacesMessage.SEVERITY_INFO, "Consumo de inventario descontado.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void eliminar(Long id) {
        try {
            insumoService.eliminar(id);
            if (id != null && id.equals(editandoId)) {
                limpiarFormulario();
            }
            recargar();
            addMessage(FacesMessage.SEVERITY_INFO, "Insumo eliminado.");
        } catch (BusinessException ex) {
            addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    public void limpiarFormulario() {
        editandoId = null;
        codigo = null;
        nombre = null;
        unidadMedida = UnidadMedida.KILOGRAMOS;
        stockActual = null;
        stockMinimo = null;
        costoUnitario = null;
        proveedor = null;
    }

    private void addMessage(FacesMessage.Severity severity, String text) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, text, null));
        }
    }
}
