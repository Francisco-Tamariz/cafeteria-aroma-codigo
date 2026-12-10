package com.cafeteria.pattern.singleton;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * PATRÓN DE DISEÑO: SINGLETON (Initialization-on-demand holder, thread-safe).
 * <p>
 * Centraliza los parámetros globales de configuración de la cafetería (tasa de IVA,
 * moneda, umbral de puntos de fidelidad y generación secuencial de folios de venta),
 * garantizando una única instancia compartida en toda la aplicación.
 */
public final class CafeteriaConfig {

    private static final DateTimeFormatter FOLIO_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final String nombreCafeteria;
    private final String moneda;
    private final BigDecimal tasaIva;
    private final BigDecimal pesosPorPunto;
    private final int umbralFrecuente;
    private final int umbralVip;
    private final AtomicLong secuenciaFolio;

    private CafeteriaConfig() {
        this.nombreCafeteria = "Aroma & Código Coffee Lab";
        this.moneda = "MXN";
        this.tasaIva = new BigDecimal("0.16");
        this.pesosPorPunto = new BigDecimal("10.00");
        this.umbralFrecuente = 100;
        this.umbralVip = 300;
        this.secuenciaFolio = new AtomicLong(1000L);
    }

    private static final class Holder {
        private static final CafeteriaConfig INSTANCE = new CafeteriaConfig();
    }

    /**
     * Devuelve la única instancia global de configuración de la cafetería.
     */
    public static CafeteriaConfig getInstance() {
        return Holder.INSTANCE;
    }

    public String getNombreCafeteria() {
        return nombreCafeteria;
    }

    public String getMoneda() {
        return moneda;
    }

    public BigDecimal getTasaIva() {
        return tasaIva;
    }

    public BigDecimal getPesosPorPunto() {
        return pesosPorPunto;
    }

    public int getUmbralFrecuente() {
        return umbralFrecuente;
    }

    public int getUmbralVip() {
        return umbralVip;
    }

    /**
     * Genera un folio único de venta con formato CAF-YYYYMMDD-NNNN.
     */
    public String generarFolio() {
        String fecha = LocalDateTime.now().format(FOLIO_DATE_FMT);
        long numero = secuenciaFolio.incrementAndGet();
        return "CAF-" + fecha + "-" + numero;
    }
}
