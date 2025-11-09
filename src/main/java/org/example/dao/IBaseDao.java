package org.example.dao;

import org.example.model.Identifiable;
import java.sql.SQLException;
import java.util.Optional;

public interface IBaseDao<T extends Identifiable> {
    T save(T entity) throws SQLException;
    Optional<T> findById(Long id) throws SQLException;
    boolean update(T entity) throws SQLException;
    boolean delete(Long id) throws SQLException;
}