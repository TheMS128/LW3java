package org.example.test;

import org.example.dao.IBaseDao;
import org.example.dao.BaseDaoConfiguration;
import org.example.enums.Tables;
import org.example.mappers.PreparedStatementFiller;
import org.example.mappers.ResultSetMapper;
import org.example.model.Project;
import org.junit.jupiter.api.*;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DisplayNameGeneration(DisplayNameGenerator.Standard.class)
@DisplayName("DAO Tests for Project")
public class ProjectDaoTest {

    private static final ResultSetMapper<Project> PROJECT_MAPPER = rs ->
            new Project(
                    rs.getLong("project_id"),
                    rs.getString("project_name"),
                    rs.getDouble("budget"),
                    rs.getDate("start_date").toLocalDate()
            );

    // Филлер: заполняет PreparedStatement данными из Project
    private static final PreparedStatementFiller<Project> PROJECT_FILLER = (ps, project, isUpdate) -> {
        int index = 1;
        // Заполнение всех полей, кроме ID
        ps.setString(index++, project.getName());
        ps.setDouble(index++, project.getBudget());
        ps.setDate(index++, Date.valueOf(project.getStartDate()));

        if (isUpdate) {
            // Для UPDATE ID всегда идет последним, для WHERE-условия
            ps.setLong(index, project.getId());
        }
    };

    private final IBaseDao<Project> projectDao = new BaseDaoConfiguration<>(
            Tables.PROJECTS_TABLE,
            "project_name, budget, start_date",
            "project_name = ?, budget = ?, start_date = ?",
            PROJECT_MAPPER,
            PROJECT_FILLER
    );


    private Project createBaseProject() {
        return new Project(null, "Test Project for CRUD", 10000.50, LocalDate.of(2025, 10, 15));
    }

    @Test
    @DisplayName("1. Тест CRUD: Вставка и получение (Create & Read)")
    void testSaveAndFindById() throws SQLException {
        // 1. CREATE
        Project newProject = createBaseProject();
        Project savedProject = projectDao.save(newProject);
        Long projectId = savedProject.getId();

        assertThat(projectId).as("ID должен быть сгенерирован").isNotNull().isPositive();

        // 2. READ
        Optional<Project> foundOptional = projectDao.findById(projectId);
        assertThat(foundOptional).as("Проект должен быть найден").isPresent();

        Project found = foundOptional.get();

        // Проверки специфичных полей
        assertThat(found.getName()).as("Имя должно совпадать").isEqualTo(newProject.getName());
        assertThat(found.getBudget()).as("Бюджет должен совпадать").isEqualTo(newProject.getBudget());

        // Cleanup
        projectDao.delete(projectId);
    }

    @Test
    @DisplayName("2. Тест CRUD: Изменение (Update)")
    void testUpdate() throws SQLException {
        // 1. Создание
        Project initialProject = projectDao.save(createBaseProject());
        Long projectId = initialProject.getId();

        // 2. Изменение данных
        String newName = "Updated Name by AssertJ";
        initialProject.setName(newName);
        Double newBudget = 25000.00;
        initialProject.setBudget(newBudget); // Предполагая, что у Project есть setBudget

        // 3. UPDATE
        boolean isUpdated = projectDao.update(initialProject);
        assertThat(isUpdated).as("Метод update должен вернуть true").isTrue();

        // 4. Проверка (READ)
        Optional<Project> updatedProject = projectDao.findById(projectId);

        assertThat(updatedProject).as("Проект должен существовать после обновления").isPresent();
        assertThat(updatedProject.get().getName()).as("Имя должно быть обновлено").isEqualTo(newName);
        assertThat(updatedProject.get().getBudget()).as("Бюджет должен быть обновлен").isEqualTo(newBudget);

        // Cleanup
        projectDao.delete(projectId);
    }

    @Test
    @DisplayName("3. Тест CRUD: Удаление (Delete)")
    void testDelete() throws SQLException {
        // 1. Создание
        Project savedProject = projectDao.save(createBaseProject());
        Long projectId = savedProject.getId();

        // 2. DELETE
        boolean isDeleted = projectDao.delete(projectId);
        assertThat(isDeleted).as("Операция удаления должна быть успешной").isTrue();

        // 3. Проверка (READ)
        Optional<Project> foundProject = projectDao.findById(projectId);
        assertThat(foundProject).as("Проект не должен быть найден после удаления").isEmpty();
    }
}