package org.example.dao;

import lombok.Getter;
import org.example.config.ConnectionManager;
import org.example.mappers.PreparedStatementFiller; // НОВЫЙ ИМПОРТ
import org.example.mappers.ResultSetMapper; // НОВЫЙ ИМПОРТ
import org.example.enums.Tables;
import org.example.model.Identifiable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

@Getter
public class BaseDaoConfiguration<T extends Identifiable> implements IBaseDao<T> {

    private final String tableName;
    private final String idColumnName;
    private final String insertColumns;
    private final String updateSetClause;

    private final ResultSetMapper<T> mapper;
    private final PreparedStatementFiller<T> filler;

    /**
     * Конструктор для универсальной настройки DAO.
     * @param table Enum-таблица, содержащая имена таблицы и ID-столбца.
     * @param insertColumns Строка столбцов для INSERT (например: "name, budget, start_date").
     * @param updateSetClause Строка для SET в UPDATE (например: "name = ?, budget = ?, start_date = ?").
     * @param mapper Маппер для преобразования ResultSet в T.
     * @param filler Филлер для заполнения PreparedStatement из T.
     */
    public BaseDaoConfiguration(Tables table,
                                String insertColumns,
                                String updateSetClause,
                                ResultSetMapper<T> mapper,
                                PreparedStatementFiller<T> filler) {
        this.tableName = table.getTableName();
        this.idColumnName = table.getIdColumnName();
        this.insertColumns = insertColumns;
        this.updateSetClause = updateSetClause;
        this.mapper = mapper;
        this.filler = filler;
    }

    // =================================================================================
    // 1. SAVE (CREATE)
    // =================================================================================
    @Override
    public T save(T entity) throws SQLException {
        String placeholders = insertColumns.replaceAll("[^,]+", "?");

        String insertSql = String.format("INSERT INTO %s (%s) VALUES (%s)",
                tableName, insertColumns, placeholders);

        try (Connection connection = ConnectionManager.getConnectionByDataSource();
             PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

            filler.fill(ps, entity, false); // isUpdate = false

            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                }
            }
        }
        return entity;
    }

    @Override
    public Optional<T> findById(Long id) throws SQLException {
        String selectSql = String.format("SELECT * FROM %s WHERE %s = ?",
                tableName, idColumnName);

        try (Connection connection = ConnectionManager.getConnectionByDataSource();
             PreparedStatement ps = connection.prepareStatement(selectSql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapper.map(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean update(T entity) throws SQLException {
        String updateSql = String.format("UPDATE %s SET %s WHERE %s = ?",
                tableName, updateSetClause, idColumnName);

        try (Connection connection = ConnectionManager.getConnectionByDataSource();
             PreparedStatement ps = connection.prepareStatement(updateSql)) {

            filler.fill(ps, entity, true);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        String deleteSql = String.format("DELETE FROM %s WHERE %s = ?", tableName, idColumnName);

        try (Connection connection = ConnectionManager.getConnectionByDataSource();
             PreparedStatement ps = connection.prepareStatement(deleteSql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}