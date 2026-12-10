package com.cafeteria.pattern;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.DetallePedido;
import com.cafeteria.entity.Producto;
import com.cafeteria.entity.TipoMembresia;
import com.cafeteria.pattern.factory.PromocionStrategyFactory;
import com.cafeteria.pattern.singleton.CafeteriaConfig;
import com.cafeteria.pattern.strategy.PromocionStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DesignPatternsTest {

    @Test
    void singletonDevuelveMismaInstanciaYGeneraFoliosUnicos() {
        CafeteriaConfig c1 = CafeteriaConfig.getInstance();
        CafeteriaConfig c2 = CafeteriaConfig.getInstance();

        assertSame(c1, c2);
        assertEquals("MXN", c1.getMoneda());
        assertEquals(new BigDecimal("0.16"), c1.getTasaIva());
        assertEquals(new BigDecimal("10.00"), c1.getPesosPorPunto());
        assertEquals(100, c1.getUmbralFrecuente());
        assertEquals(300, c1.getUmbralVip());
        assertNotNull(c1.getNombreCafeteria());

        String folio1 = c1.generarFolio();
        String folio2 = c1.generarFolio();
        assertTrue(folio1.startsWith("CAF-"));
        assertNotEquals(folio1, folio2);
    }

    @Test
    void factoryCreaEstrategiasPorCodigoYPorCliente() {
        assertEquals("NINGUNA", PromocionStrategyFactory.crearPorCodigo(null).getCodigo());
        assertEquals("NINGUNA", PromocionStrategyFactory.crearPorCodigo("  ").getCodigo());
        assertEquals("NINGUNA", PromocionStrategyFactory.crearPorCodigo("DESCONOCIDO").getCodigo());
        assertEquals("FRECUENTE", PromocionStrategyFactory.crearPorCodigo("frecuente").getCodigo());
        assertEquals("VIP", PromocionStrategyFactory.crearPorCodigo("VIP").getCodigo());
        assertEquals("HORA_FELIZ", PromocionStrategyFactory.crearPorCodigo("hora_feliz").getCodigo());
        assertEquals("COMBO", PromocionStrategyFactory.crearPorCodigo("COMBO").getCodigo());

        Cliente vip = Cliente.builder().tipoMembresia(TipoMembresia.VIP).build();
        Cliente frec = Cliente.builder().tipoMembresia(TipoMembresia.FRECUENTE).build();
        Cliente reg = Cliente.builder().tipoMembresia(TipoMembresia.REGULAR).build();
        Cliente sinMembresia = Cliente.builder().build();

        assertEquals("VIP", PromocionStrategyFactory.crear("AUTO", vip).getCodigo());
        assertEquals("FRECUENTE", PromocionStrategyFactory.crear("", frec).getCodigo());
        assertEquals("NINGUNA", PromocionStrategyFactory.crear(null, reg).getCodigo());
        assertEquals("NINGUNA", PromocionStrategyFactory.crear(null, sinMembresia).getCodigo());
        assertEquals("NINGUNA", PromocionStrategyFactory.crear(null, null).getCodigo());
        assertEquals("HORA_FELIZ", PromocionStrategyFactory.crear("HORA_FELIZ", vip).getCodigo());
        assertEquals(6, PromocionStrategyFactory.codigosDisponibles().size());
    }

    @Test
    void estrategiasCalculanDescuentosCorrectamente() {
        Producto latte = Producto.builder().categoria(CategoriaProducto.BEBIDA_CALIENTE).precio(new BigDecimal("60.00")).build();
        Producto coldBrew = Producto.builder().categoria(CategoriaProducto.BEBIDA_FRIA).precio(new BigDecimal("80.00")).build();
        Producto croissant = Producto.builder().categoria(CategoriaProducto.PANADERIA).precio(new BigDecimal("50.00")).build();

        List<DetallePedido> detalles = List.of(
                DetallePedido.builder().producto(latte).cantidad(1).subtotalLinea(new BigDecimal("60.00")).build(),
                DetallePedido.builder().producto(coldBrew).cantidad(1).subtotalLinea(new BigDecimal("80.00")).build(),
                DetallePedido.builder().producto(croissant).cantidad(1).subtotalLinea(new BigDecimal("50.00")).build()
        );
        BigDecimal subtotal = new BigDecimal("190.00");

        PromocionStrategy ninguna = PromocionStrategyFactory.crearPorCodigo("NINGUNA");
        assertEquals(new BigDecimal("0.00"), ninguna.calcularDescuento(subtotal, detalles));
        assertFalse(ninguna.getDescripcion().isBlank());

        PromocionStrategy frecuente = PromocionStrategyFactory.crearPorCodigo("FRECUENTE");
        assertEquals(new BigDecimal("19.00"), frecuente.calcularDescuento(subtotal, detalles));
        assertEquals(new BigDecimal("0.00"), frecuente.calcularDescuento(null, detalles));
        assertEquals(new BigDecimal("0.00"), frecuente.calcularDescuento(BigDecimal.ZERO, detalles));
        assertFalse(frecuente.getDescripcion().isBlank());

        PromocionStrategy vip = PromocionStrategyFactory.crearPorCodigo("VIP");
        assertEquals(new BigDecimal("38.00"), vip.calcularDescuento(subtotal, detalles));
        assertEquals(new BigDecimal("0.00"), vip.calcularDescuento(null, detalles));
        assertEquals(new BigDecimal("0.00"), vip.calcularDescuento(new BigDecimal("-5"), detalles));
        assertFalse(vip.getDescripcion().isBlank());

        PromocionStrategy horaFeliz = PromocionStrategyFactory.crearPorCodigo("HORA_FELIZ");
        // Bebidas = 60 + 80 = 140 -> 15% = 21.00
        assertEquals(new BigDecimal("21.00"), horaFeliz.calcularDescuento(subtotal, detalles));
        assertEquals(new BigDecimal("0.00"), horaFeliz.calcularDescuento(subtotal, null));
        assertEquals(new BigDecimal("0.00"), horaFeliz.calcularDescuento(subtotal, List.of()));
        assertFalse(horaFeliz.getDescripcion().isBlank());

        PromocionStrategy combo = PromocionStrategyFactory.crearPorCodigo("COMBO");
        // 3 artículos -> 12% de 190 = 22.80
        assertEquals(new BigDecimal("22.80"), combo.calcularDescuento(subtotal, detalles));
        // Menos de 3 artículos -> 0.00
        assertEquals(new BigDecimal("0.00"), combo.calcularDescuento(new BigDecimal("60.00"), List.of(detalles.get(0))));
        assertEquals(new BigDecimal("0.00"), combo.calcularDescuento(null, detalles));
        assertEquals(new BigDecimal("0.00"), combo.calcularDescuento(subtotal, null));
        assertFalse(combo.getDescripcion().isBlank());
    }
}
