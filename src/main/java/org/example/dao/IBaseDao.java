package org.example.dao;

import org.example.config.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

public interface IBaseDao<T> {
    T save(T project) throws SQLException;
    Optional<T> findById(Long id) throws SQLException;
    boolean update(T project) throws SQLException;
    boolean delete(Long id) throws SQLException;

    default boolean deleteById(Long id,
                               String tableName,
                               String idColumnName) throws SQLException {
        String sql = String.format("DELETE FROM %s WHERE %s = ?", tableName, idColumnName);

        try (Connection connection = ConnectionManager.getConnectionByDataSource();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setLong(1, id);

            return stmt.executeUpdate() > 0;
        }
    }
}