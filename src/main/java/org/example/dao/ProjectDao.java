package org.example.dao;

import org.example.model.Project;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Optional;

@Repository
public class ProjectDao implements IBaseDao<Project> {

    private final DataSource dataSource;

    @Autowired
    public ProjectDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public Project save(Project entity) throws SQLException {
        String sql = "INSERT INTO projects (project_name, budget, start_date) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getName());
            ps.setDouble(2, entity.getBudget());
            ps.setDate(3, Date.valueOf(entity.getStartDate()));

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getLong(1));
                }
            }
        }
        return entity;
    }

    @Override
    public Optional<Project> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM projects WHERE project_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Project(
                            rs.getLong("project_id"),
                            rs.getString("project_name"),
                            rs.getDouble("budget"),
                            rs.getDate("start_date").toLocalDate()
                    ));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean update(Project entity) throws SQLException {
        String sql = "UPDATE projects SET project_name=?, budget=?, start_date=? WHERE project_id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getName());
            ps.setDouble(2, entity.getBudget());
            ps.setDate(3, Date.valueOf(entity.getStartDate()));
            ps.setLong(4, entity.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM projects WHERE project_id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
