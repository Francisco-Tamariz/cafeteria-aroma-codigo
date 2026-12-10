package com.cafeteria.pattern.factory;

import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.TipoMembresia;
import com.cafeteria.pattern.strategy.ClienteFrecuenteStrategy;
import com.cafeteria.pattern.strategy.ClienteVipStrategy;
import com.cafeteria.pattern.strategy.ComboCafeteriaStrategy;
import com.cafeteria.pattern.strategy.HoraFelizStrategy;
import com.cafeteria.pattern.strategy.PromocionStrategy;
import com.cafeteria.pattern.strategy.SinDescuentoStrategy;

import java.util.List;

/**
 * PATRÓN DE DISEÑO: FACTORY METHOD.
 * <p>
 * Encapsula la instanciación de la estrategia de promoción adecuada a partir de
 * un código de promoción explícito o del nivel de membresía de un cliente.
 */
public final class PromocionStrategyFactory {

    private PromocionStrategyFactory() {
        // Fábrica estática: no instanciable.
    }

    /**
     * Crea una estrategia de promoción a partir de su código o, si el código es
     * {@code AUTO} / vacío, infiere la estrategia según la membresía del cliente.
     */
    public static PromocionStrategy crear(String codigoPromocion, Cliente cliente) {
        if (codigoPromocion != null && !codigoPromocion.isBlank()
                && !"AUTO".equalsIgnoreCase(codigoPromocion.trim())) {
            return crearPorCodigo(codigoPromocion.trim().toUpperCase());
        }
        return crearPorCliente(cliente);
    }

    /**
     * Crea la estrategia exacta correspondiente al código proporcionado.
     */
    public static PromocionStrategy crearPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return new SinDescuentoStrategy();
        }
        return switch (codigo.trim().toUpperCase()) {
            case "FRECUENTE" -> new ClienteFrecuenteStrategy();
            case "VIP" -> new ClienteVipStrategy();
            case "HORA_FELIZ" -> new HoraFelizStrategy();
            case "COMBO" -> new ComboCafeteriaStrategy();
            default -> new SinDescuentoStrategy();
        };
    }

    /**
     * Selecciona automáticamente la promoción correspondiente al nivel de membresía del cliente.
     */
    public static PromocionStrategy crearPorCliente(Cliente cliente) {
        if (cliente == null || cliente.getTipoMembresia() == null) {
            return new SinDescuentoStrategy();
        }
        TipoMembresia membresia = cliente.getTipoMembresia();
        return switch (membresia) {
            case VIP -> new ClienteVipStrategy();
            case FRECUENTE -> new ClienteFrecuenteStrategy();
            case REGULAR -> new SinDescuentoStrategy();
        };
    }

    /**
     * Devuelve los códigos de promoción seleccionables desde la interfaz de Punto de Venta.
     */
    public static List<String> codigosDisponibles() {
        return List.of("AUTO", "NINGUNA", "FRECUENTE", "VIP", "HORA_FELIZ", "COMBO");
    }
}
