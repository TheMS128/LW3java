package org.example.mappers;

import java.sql.PreparedStatement;
import java.sql.SQLException;

@FunctionalInterface
public interface PreparedStatementFiller<T> {
    void fill(PreparedStatement ps, T entity, boolean isUpdate) throws SQLException;
}