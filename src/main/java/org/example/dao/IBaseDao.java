package org.example.dao;

import java.sql.SQLException;
import java.util.Optional;

public interface IBaseDao<T> {
    T save(T project) throws SQLException;
    Optional<T> findById(Long id) throws SQLException;
    boolean update(T project) throws SQLException;
    boolean delete(Long id) throws SQLException;
}