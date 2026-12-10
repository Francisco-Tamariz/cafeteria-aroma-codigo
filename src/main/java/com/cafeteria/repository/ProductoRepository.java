package com.cafeteria.repository;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Producto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA (Patrón DAO/Repository) para la entidad {@link Producto}.
 */
@ApplicationScoped
public class ProductoRepository implements GenericRepository<Producto, Long> {

    @PersistenceContext(unitName = "cafeteriaPU")
    private EntityManager em;

    @Override
    public Optional<Producto> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(Producto.class, id));
    }

    @Override
    public List<Producto> findAll() {
        return em.createQuery("SELECT p FROM Producto p ORDER BY p.categoria ASC, p.nombre ASC", Producto.class)
                .getResultList();
    }

    public List<Producto> findDisponibles() {
        return em.createQuery(
                        "SELECT p FROM Producto p WHERE p.disponible = true AND p.stock > 0 ORDER BY p.nombre ASC",
                        Producto.class)
                .getResultList();
    }

    public List<Producto> findByCategoria(CategoriaProducto categoria) {
        return em.createQuery(
                        "SELECT p FROM Producto p WHERE p.categoria = :categoria ORDER BY p.nombre ASC",
                        Producto.class)
                .setParameter("categoria", categoria)
                .getResultList();
    }

    public Optional<Producto> findByCodigo(String codigo) {
        return em.createQuery("SELECT p FROM Producto p WHERE p.codigo = :codigo", Producto.class)
                .setParameter("codigo", codigo)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Producto save(Producto entity) {
        if (entity.getId() == null) {
            em.persist(entity);
            return entity;
        }
        return em.merge(entity);
    }

    @Override
    public void delete(Producto entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
