package org.delcom.ifs25035springboottuturtoba.domain.repository;

import java.util.List;
import java.util.function.Predicate;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;

public interface IRepository<T, K> {

    List<T> findAll();

    T findById(K id) throws EntityNotFoundException;

    T update(T entity) throws EntityNotFoundException;

    void delete(K id) throws EntityNotFoundException;

    default List<T> findBy(Predicate<T> syarat) {
        return findAll().stream().filter(syarat).toList();
    }

    default int count() {
        return findAll().size();
    }
}