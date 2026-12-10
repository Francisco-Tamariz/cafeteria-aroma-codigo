package com.cafeteria.service;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Producto;
import com.cafeteria.repository.ProductoRepository;
import com.cafeteria.validation.BusinessException;
import com.cafeteria.validation.ValidationUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de negocio para la gestión del catálogo de productos y bebidas.
 */
@ApplicationScoped
@Slf4j
public class ProductoService {

    @Inject
    private ProductoRepository productoRepository;

    public ProductoService() {
        // Constructor requerido por CDI.
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public List<Producto> listarDisponibles() {
        return productoRepository.findDisponibles();
    }

    public List<Producto> listarPorCategoria(CategoriaProducto categoria) {
        if (categoria == null) {
            return listarTodos();
        }
        return productoRepository.findByCategoria(categoria);
    }

    public Producto buscarPorId(Long id) {
        ValidationUtils.requireNotNull(id, "id");
        return productoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Producto no encontrado con ID " + id, 404));
    }

    @Transactional
    public Producto crear(String codigo, String nombre, String descripcion,
                          CategoriaProducto categoria, BigDecimal precio, Integer stock, Boolean disponible) {
        String cleanCodigo = ValidationUtils.requireCode(codigo, "código");
        String cleanNombre = ValidationUtils.requireText(nombre, "nombre", 120);
        String cleanDesc = ValidationUtils.optionalText(descripcion, "descripción", 500);
        CategoriaProducto validCategoria = ValidationUtils.requireNotNull(categoria, "categoría");
        BigDecimal validPrecio = ValidationUtils.requirePositiveAmount(precio, "precio");
        int validStock = ValidationUtils.requireNonNegativeInt(stock, "stock");

        if (productoRepository.findByCodigo(cleanCodigo).isPresent()) {
            throw new BusinessException("Ya existe un producto con el código " + cleanCodigo, 409);
        }

        boolean isDisponible = (disponible != null ? disponible : true) && validStock > 0;

        Producto producto = Producto.builder()
                .codigo(cleanCodigo)
                .nombre(cleanNombre)
                .descripcion(cleanDesc)
                .categoria(validCategoria)
                .precio(validPrecio)
                .stock(validStock)
                .disponible(isDisponible)
                .build();

        Producto guardado = productoRepository.save(producto);
        log.info("Producto creado. id={}, codigo={}", guardado.getId(), guardado.getCodigo());
        return guardado;
    }

    @Transactional
    public Producto actualizar(Long id, String codigo, String nombre, String descripcion,
                               CategoriaProducto categoria, BigDecimal precio, Integer stock, Boolean disponible) {
        Producto existente = buscarPorId(id);

        String cleanCodigo = ValidationUtils.requireCode(codigo, "código");
        String cleanNombre = ValidationUtils.requireText(nombre, "nombre", 120);
        String cleanDesc = ValidationUtils.optionalText(descripcion, "descripción", 500);
        CategoriaProducto validCategoria = ValidationUtils.requireNotNull(categoria, "categoría");
        BigDecimal validPrecio = ValidationUtils.requirePositiveAmount(precio, "precio");
        int validStock = ValidationUtils.requireNonNegativeInt(stock, "stock");

        productoRepository.findByCodigo(cleanCodigo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new BusinessException("Ya existe otro producto con el código " + cleanCodigo, 409);
                });

        existente.setCodigo(cleanCodigo);
        existente.setNombre(cleanNombre);
        existente.setDescripcion(cleanDesc);
        existente.setCategoria(validCategoria);
        existente.setPrecio(validPrecio);
        existente.setStock(validStock);
        existente.setDisponible((disponible != null ? disponible : Boolean.TRUE.equals(existente.getDisponible())) && validStock > 0);

        Producto actualizado = productoRepository.save(existente);
        log.info("Producto actualizado. id={}, codigo={}", actualizado.getId(), actualizado.getCodigo());
        return actualizado;
    }

    @Transactional
    public Producto cambiarDisponibilidad(Long id) {
        Producto producto = buscarPorId(id);
        boolean nuevoEstado = !Boolean.TRUE.equals(producto.getDisponible());
        if (nuevoEstado && producto.getStock() <= 0) {
            throw new BusinessException("No se puede activar un producto sin stock disponible.");
        }
        producto.setDisponible(nuevoEstado);
        return productoRepository.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);
        productoRepository.delete(producto);
        log.info("Producto eliminado. id={}, codigo={}", producto.getId(), producto.getCodigo());
    }
}
