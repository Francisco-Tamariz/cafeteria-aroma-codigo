package com.cafeteria.repository;

import java.util.List;
import java.util.Optional;

/**
 * PATRÓN DE DISEÑO: DAO / REPOSITORY.
 * <p>
 * Contrato genérico de acceso a datos que desacopla la lógica de negocio
 * de la capa de persistencia JPA ({@code EntityManager}).
 *
 * @param <T>  tipo de entidad administrada
 * @param <ID> tipo de la llave primaria
 */
public interface GenericRepository<T, ID> {

    Optional<T> findById(ID id);

    List<T> findAll();

    T save(T entity);

    void delete(T entity);
}
