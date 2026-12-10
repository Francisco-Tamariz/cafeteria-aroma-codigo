package com.cafeteria.repository;

import com.cafeteria.entity.EstadoPedido;
import com.cafeteria.entity.Pedido;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA (Patrón DAO/Repository) para la entidad {@link Pedido} y sus detalles.
 */
@ApplicationScoped
public class PedidoRepository implements GenericRepository<Pedido, Long> {

    @PersistenceContext(unitName = "cafeteriaPU")
    private EntityManager em;

    @Override
    public Optional<Pedido> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(Pedido.class, id));
    }

    @Override
    public List<Pedido> findAll() {
        return em.createQuery("SELECT p FROM Pedido p ORDER BY p.fechaPedido DESC", Pedido.class)
                .getResultList();
    }

    public List<Pedido> findByEstado(EstadoPedido estado) {
        return em.createQuery(
                        "SELECT p FROM Pedido p WHERE p.estado = :estado ORDER BY p.fechaPedido DESC",
                        Pedido.class)
                .setParameter("estado", estado)
                .getResultList();
    }

    public Optional<Pedido> findByFolio(String folio) {
        return em.createQuery("SELECT p FROM Pedido p WHERE p.folio = :folio", Pedido.class)
                .setParameter("folio", folio)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Pedido save(Pedido entity) {
        if (entity.getId() == null) {
            em.persist(entity);
            return entity;
        }
        return em.merge(entity);
    }

    @Override
    public void delete(Pedido entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
