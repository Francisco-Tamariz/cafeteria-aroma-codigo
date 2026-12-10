package com.cafeteria.service;

import com.cafeteria.entity.Insumo;
import com.cafeteria.entity.UnidadMedida;
import com.cafeteria.repository.InsumoRepository;
import com.cafeteria.validation.BusinessException;
import com.cafeteria.validation.ValidationUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de negocio para el control de inventario de insumos y materia prima.
 */
@ApplicationScoped
@Slf4j
public class InsumoService {

    @Inject
    private InsumoRepository insumoRepository;

    public InsumoService() {
        // Constructor requerido por CDI.
    }

    public List<Insumo> listarTodos() {
        return insumoRepository.findAll();
    }

    public List<Insumo> listarBajoStock() {
        return insumoRepository.findBajoStock();
    }

    public Insumo buscarPorId(Long id) {
        ValidationUtils.requireNotNull(id, "id");
        return insumoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Insumo no encontrado con ID " + id, 404));
    }

    @Transactional
    public Insumo crear(String codigo, String nombre, UnidadMedida unidadMedida,
                        BigDecimal stockActual, BigDecimal stockMinimo,
                        BigDecimal costoUnitario, String proveedor) {
        String cleanCodigo = ValidationUtils.requireCode(codigo, "código");
        String cleanNombre = ValidationUtils.requireText(nombre, "nombre", 120);
        UnidadMedida validUnidad = ValidationUtils.requireNotNull(unidadMedida, "unidad de medida");
        BigDecimal validActual = ValidationUtils.requireNonNegativeAmount(stockActual, "stock actual");
        BigDecimal validMinimo = ValidationUtils.requireNonNegativeAmount(stockMinimo, "stock mínimo");
        BigDecimal validCosto = ValidationUtils.requirePositiveAmount(costoUnitario, "costo unitario");
        String cleanProveedor = ValidationUtils.requireText(proveedor, "proveedor", 120);

        if (insumoRepository.findByCodigo(cleanCodigo).isPresent()) {
            throw new BusinessException("Ya existe un insumo con el código " + cleanCodigo, 409);
        }

        Insumo insumo = Insumo.builder()
                .codigo(cleanCodigo)
                .nombre(cleanNombre)
                .unidadMedida(validUnidad)
                .stockActual(validActual)
                .stockMinimo(validMinimo)
                .costoUnitario(validCosto)
                .proveedor(cleanProveedor)
                .build();

        Insumo guardado = insumoRepository.save(insumo);
        log.info("Insumo creado. id={}, codigo={}", guardado.getId(), guardado.getCodigo());
        return guardado;
    }

    @Transactional
    public Insumo actualizar(Long id, String codigo, String nombre, UnidadMedida unidadMedida,
                             BigDecimal stockActual, BigDecimal stockMinimo,
                             BigDecimal costoUnitario, String proveedor) {
        Insumo existente = buscarPorId(id);

        String cleanCodigo = ValidationUtils.requireCode(codigo, "código");
        String cleanNombre = ValidationUtils.requireText(nombre, "nombre", 120);
        UnidadMedida validUnidad = ValidationUtils.requireNotNull(unidadMedida, "unidad de medida");
        BigDecimal validActual = ValidationUtils.requireNonNegativeAmount(stockActual, "stock actual");
        BigDecimal validMinimo = ValidationUtils.requireNonNegativeAmount(stockMinimo, "stock mínimo");
        BigDecimal validCosto = ValidationUtils.requirePositiveAmount(costoUnitario, "costo unitario");
        String cleanProveedor = ValidationUtils.requireText(proveedor, "proveedor", 120);

        insumoRepository.findByCodigo(cleanCodigo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new BusinessException("Ya existe otro insumo con el código " + cleanCodigo, 409);
                });

        existente.setCodigo(cleanCodigo);
        existente.setNombre(cleanNombre);
        existente.setUnidadMedida(validUnidad);
        existente.setStockActual(validActual);
        existente.setStockMinimo(validMinimo);
        existente.setCostoUnitario(validCosto);
        existente.setProveedor(cleanProveedor);

        return insumoRepository.save(existente);
    }

    /**
     * Registra un reabastecimiento (entrada) al inventario de un insumo.
     */
    @Transactional
    public Insumo registrarEntrada(Long id, BigDecimal cantidad) {
        BigDecimal validCantidad = ValidationUtils.requirePositiveAmount(cantidad, "cantidad");
        Insumo insumo = buscarPorId(id);
        insumo.setStockActual(insumo.getStockActual().add(validCantidad));
        Insumo actualizado = insumoRepository.save(insumo);
        log.info("Entrada de insumo registrada. id={}, cantidad={}, nuevoStock={}",
                id, validCantidad, actualizado.getStockActual());
        return actualizado;
    }

    /**
     * Registra un consumo (salida) de inventario validando existencias suficientes.
     */
    @Transactional
    public Insumo registrarConsumo(Long id, BigDecimal cantidad) {
        BigDecimal validCantidad = ValidationUtils.requirePositiveAmount(cantidad, "cantidad");
        Insumo insumo = buscarPorId(id);
        if (insumo.getStockActual().compareTo(validCantidad) < 0) {
            throw new BusinessException(
                    "Stock insuficiente para el insumo '" + insumo.getNombre()
                            + "'. Disponible: " + insumo.getStockActual()
            );
        }
        insumo.setStockActual(insumo.getStockActual().subtract(validCantidad));
        Insumo actualizado = insumoRepository.save(insumo);
        log.info("Consumo de insumo registrado. id={}, cantidad={}, nuevoStock={}",
                id, validCantidad, actualizado.getStockActual());
        return actualizado;
    }

    @Transactional
    public void eliminar(Long id) {
        Insumo insumo = buscarPorId(id);
        insumoRepository.delete(insumo);
        log.info("Insumo eliminado. id={}, codigo={}", insumo.getId(), insumo.getCodigo());
    }
}
