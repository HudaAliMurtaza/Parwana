package com.parwana.db.dao;

import java.util.List;

/**
 * [GRASP — Protected Variation] + [Polymorphism]
 * Generic base interface for all DAO classes.
 * Controllers depend on this interface, not concrete implementations.
 *
 * @param <T> the entity type this DAO manages
 */
public interface BaseDAO<T> {
    List<T> findAll();
}
