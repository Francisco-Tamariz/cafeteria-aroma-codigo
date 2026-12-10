package com.cafeteria.repository;

import com.cafeteria.entity.Insumo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA (Patrón DAO/Repository) para la entidad {@link Insumo}.
 */
@ApplicationScoped
public class InsumoRepository implements GenericRepository<Insumo, Long> {

    @PersistenceContext(unitName = "cafeteriaPU")
    private EntityManager em;

    @Override
    public Optional<Insumo> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(Insumo.class, id));
    }

    @Override
    public List<Insumo> findAll() {
        return em.createQuery("SELECT i FROM Insumo i ORDER BY i.nombre ASC", Insumo.class)
                .getResultList();
    }

    public List<Insumo> findBajoStock() {
        return em.createQuery(
                        "SELECT i FROM Insumo i WHERE i.stockActual <= i.stockMinimo ORDER BY i.stockActual ASC",
                        Insumo.class)
                .getResultList();
    }

    public Optional<Insumo> findByCodigo(String codigo) {
        return em.createQuery("SELECT i FROM Insumo i WHERE i.codigo = :codigo", Insumo.class)
                .setParameter("codigo", codigo)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Insumo save(Insumo entity) {
        if (entity.getId() == null) {
            em.persist(entity);
            return entity;
        }
        return em.merge(entity);
    }

    @Override
    public void delete(Insumo entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
