package org.example.test;

import org.example.dao.IBaseDao;
import org.example.dao.BaseDaoConfiguration;
import org.example.enums.Tables;
import org.example.mappers.PreparedStatementFiller;
import org.example.mappers.ResultSetMapper;
import org.example.model.Employee;
import org.junit.jupiter.api.*;

import java.sql.SQLException;
import java.sql.Time;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.Standard.class)
@DisplayName("DAO Tests for Employee")
public class EmployeeDaoTest {

    private static final ResultSetMapper<Employee> EMPLOYEE_MAPPER = rs ->
            new Employee(
                    rs.getLong("employee_id"),
                    rs.getString("full_name"),
                    rs.getInt("hourly_rate"),
                    rs.getTime("hire_time")
            );

    private static final PreparedStatementFiller<Employee> EMPLOYEE_FILLER = (ps, employee, isUpdate) -> {
        int index = 1;
        // Заполнение всех полей, кроме ID
        ps.setString(index++, employee.getFullName());
        ps.setInt(index++, employee.getHourlyRate());
        ps.setTime(index++, employee.getHireTime());

        if (isUpdate) {
            ps.setLong(index, employee.getId());
        }
    };

    private final IBaseDao<Employee> employeeDao = new BaseDaoConfiguration<>(
            Tables.EMPLOYEES_TABLE,
            "full_name, hourly_rate, hire_time",
            "full_name = ?, hourly_rate = ?, hire_time = ?",
            EMPLOYEE_MAPPER,
            EMPLOYEE_FILLER
    );

    private Employee createBaseEmployee() {
        return new Employee(null, "John Doe", 50, Time.valueOf(java.time.LocalTime.of(9, 0)));
    }

    @Test
    @DisplayName("1. Тест CRUD: Вставка и получение (Create & Read)")
    void testSaveAndFindById() throws SQLException {
        // 1. CREATE
        Employee newEmployee = createBaseEmployee();
        Employee savedEmployee = employeeDao.save(newEmployee);
        Long employeeId = savedEmployee.getId();

        assertThat(employeeId).as("ID должен быть сгенерирован").isNotNull().isPositive();

        // 2. READ
        Optional<Employee> foundOptional = employeeDao.findById(employeeId);
        assertThat(foundOptional).as("Сотрудник должен быть найден").isPresent();

        Employee found = foundOptional.get();

        // Проверки специфичных полей
        assertThat(found.getFullName()).as("Полное имя должно совпадать").isEqualTo(newEmployee.getFullName());
        assertThat(found.getHourlyRate()).as("Ставка должна совпадать").isEqualTo(newEmployee.getHourlyRate());

        // Cleanup
        employeeDao.delete(employeeId);
    }

    @Test
    @DisplayName("2. Тест CRUD: Изменение (Update)")
    void testUpdate() throws SQLException {
        // 1. Создание
        Employee initialEmployee = employeeDao.save(createBaseEmployee());
        Long employeeId = initialEmployee.getId();

        // 2. Изменение данных
        String newName = "Jane Smith Updated";
        int newRate = 75;

        initialEmployee.setFullName(newName);
        initialEmployee.setHourlyRate(newRate);

        // 3. UPDATE
        boolean isUpdated = employeeDao.update(initialEmployee);
        assertThat(isUpdated).as("Метод update должен вернуть true").isTrue();

        // 4. Проверка (READ)
        Optional<Employee> updatedEmployee = employeeDao.findById(employeeId);

        assertThat(updatedEmployee).as("Сотрудник должен существовать после обновления").isPresent();
        assertThat(updatedEmployee.get().getFullName()).as("Имя должно быть обновлено").isEqualTo(newName);
        assertThat(updatedEmployee.get().getHourlyRate()).as("Ставка должна быть обновлена").isEqualTo(newRate);

        // Cleanup
        employeeDao.delete(employeeId);
    }

    // =========================================================
    // 3. Тест CRUD: Удаление (Delete)
    // =========================================================
    @Test
    @DisplayName("3. Тест CRUD: Удаление (Delete)")
    void testDelete() throws SQLException {
        // 1. Создание
        Employee savedEmployee = employeeDao.save(createBaseEmployee());
        Long employeeId = savedEmployee.getId();

        // 2. DELETE
        boolean isDeleted = employeeDao.delete(employeeId);
        assertThat(isDeleted).as("Операция удаления должна быть успешной").isTrue();

        // 3. Проверка (READ)
        Optional<Employee> foundEmployee = employeeDao.findById(employeeId);
        assertThat(foundEmployee).as("Сотрудник не должен быть найден после удаления").isEmpty();
    }
}