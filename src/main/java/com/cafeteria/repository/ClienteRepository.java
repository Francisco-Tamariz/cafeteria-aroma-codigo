package com.cafeteria.repository;

import com.cafeteria.entity.Cliente;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA (Patrón DAO/Repository) para la entidad {@link Cliente}.
 */
@ApplicationScoped
public class ClienteRepository implements GenericRepository<Cliente, Long> {

    @PersistenceContext(unitName = "cafeteriaPU")
    private EntityManager em;

    @Override
    public Optional<Cliente> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(Cliente.class, id));
    }

    @Override
    public List<Cliente> findAll() {
        return em.createQuery("SELECT c FROM Cliente c ORDER BY c.nombre ASC", Cliente.class)
                .getResultList();
    }

    public List<Cliente> findActivos() {
        return em.createQuery("SELECT c FROM Cliente c WHERE c.activo = true ORDER BY c.nombre ASC", Cliente.class)
                .getResultList();
    }

    public Optional<Cliente> findByCorreo(String correo) {
        return em.createQuery("SELECT c FROM Cliente c WHERE LOWER(c.correo) = LOWER(:correo)", Cliente.class)
                .setParameter("correo", correo)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Cliente save(Cliente entity) {
        if (entity.getId() == null) {
            em.persist(entity);
            return entity;
        }
        return em.merge(entity);
    }

    @Override
    public void delete(Cliente entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
