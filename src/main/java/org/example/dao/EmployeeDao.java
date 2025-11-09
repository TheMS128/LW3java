package org.example.dao;

import org.example.model.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Optional;

@Repository
public class EmployeeDao implements IBaseDao<Employee> {

    private final DataSource dataSource;

    @Autowired
    public EmployeeDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public Employee save(Employee entity) throws SQLException {
        String insertSql = "INSERT INTO employees (full_name, hourly_rate, hire_time) VALUES (?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getFullName());
            ps.setDouble(2, entity.getHourlyRate());
            ps.setTime(3, entity.getHireTime());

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
    public Optional<Employee> findById(Long id) throws SQLException {
        String selectSql = "SELECT * FROM employees WHERE employee_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(selectSql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Employee employee = new Employee(
                            rs.getLong("employee_id"),
                            rs.getString("full_name"),
                            rs.getInt("hourly_rate"),
                            rs.getTime("hire_time")
                    );
                    return Optional.of(employee);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean update(Employee entity) throws SQLException {
        String updateSql = "UPDATE employees SET full_name = ?, hourly_rate = ?, hire_time = ? WHERE employee_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(updateSql)) {

            ps.setString(1, entity.getFullName());
            ps.setDouble(2, entity.getHourlyRate());
            ps.setTime(3, entity.getHireTime());
            ps.setLong(4, entity.getId());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        String deleteSql = "DELETE FROM employees WHERE employee_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(deleteSql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
