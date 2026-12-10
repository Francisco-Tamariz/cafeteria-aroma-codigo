package com.cafeteria.repository;

import com.cafeteria.entity.Empleado;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA (Patrón DAO/Repository) para la entidad {@link Empleado}.
 */
@ApplicationScoped
public class EmpleadoRepository implements GenericRepository<Empleado, Long> {

    @PersistenceContext(unitName = "cafeteriaPU")
    private EntityManager em;

    @Override
    public Optional<Empleado> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(Empleado.class, id));
    }

    @Override
    public List<Empleado> findAll() {
        return em.createQuery("SELECT e FROM Empleado e ORDER BY e.nombre ASC", Empleado.class)
                .getResultList();
    }

    public Optional<Empleado> findByUsername(String username) {
        return em.createQuery("SELECT e FROM Empleado e WHERE LOWER(e.username) = LOWER(:username)", Empleado.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    public Optional<Empleado> findByCorreo(String correo) {
        return em.createQuery("SELECT e FROM Empleado e WHERE LOWER(e.correo) = LOWER(:correo)", Empleado.class)
                .setParameter("correo", correo)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Empleado save(Empleado entity) {
        if (entity.getId() == null) {
            em.persist(entity);
            return entity;
        }
        return em.merge(entity);
    }

    @Override
    public void delete(Empleado entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
