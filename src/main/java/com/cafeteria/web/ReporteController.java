package com.cafeteria.web;

import com.cafeteria.entity.Insumo;
import com.cafeteria.pattern.singleton.CafeteriaConfig;
import com.cafeteria.service.InsumoService;
import com.cafeteria.service.PedidoService;
import com.cafeteria.service.ProductoService;
import com.cafeteria.service.ResumenReporte;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import lombok.Getter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador MVC para el tablero de reportes básicos de ventas e inventario.
 */
@Named
@ViewScoped
@Getter
public class ReporteController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private PedidoService pedidoService;

    @Inject
    private InsumoService insumoService;

    @Inject
    private ProductoService productoService;

    private ResumenReporte resumen;
    private List<Insumo> insumosBajoStock = new ArrayList<>();
    private int totalProductosActivos;
    private String nombreCafeteria;
    private String moneda;

    @PostConstruct
    public void init() {
        CafeteriaConfig config = CafeteriaConfig.getInstance();
        nombreCafeteria = config.getNombreCafeteria();
        moneda = config.getMoneda();
        recargar();
    }

    public void recargar() {
        resumen = pedidoService.generarResumenReporte();
        insumosBajoStock = insumoService.listarBajoStock();
        totalProductosActivos = productoService.listarDisponibles().size();
    }
}
