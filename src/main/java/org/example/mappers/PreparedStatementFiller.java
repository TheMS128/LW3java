package org.example.mappers;

import java.sql.PreparedStatement;
import java.sql.SQLException;

@FunctionalInterface
public interface PreparedStatementFiller<T> {
    /**
     * Заполняет PreparedStatement значениями из сущности.
     * @param ps PreparedStatement для заполнения.
     * @param entity Сущность с данными.
     * @param isUpdate Если true, то последним заполняется ID для WHERE-условия.
     */
    void fill(PreparedStatement ps, T entity, boolean isUpdate) throws SQLException;
}