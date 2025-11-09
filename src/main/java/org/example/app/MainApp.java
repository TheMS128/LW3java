package org.example.app;

import org.example.config.ConnectionManager;
import org.example.model.Project;
import org.example.service.ProjectService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.ApplicationContext;

import java.sql.SQLException;
import java.util.Optional;

public class MainApp {

    public static void main(String[] args) throws SQLException {
        ApplicationContext context = new AnnotationConfigApplicationContext(ConnectionManager.class);

        ProjectService projectService = context.getBean(ProjectService.class);

        Project newProject = new Project(null, "New Project", 100000.0, java.time.LocalDate.now());
        Project savedProject = projectService.saveProject(newProject);
        System.out.println("Saved project: " + savedProject);

        Optional<Project> foundProject = projectService.findProjectById(savedProject.getId());
        foundProject.ifPresent(project -> System.out.println("Found project: " + project));

        savedProject.setBudget(150000.0);
        boolean updated = projectService.updateProject(savedProject);
        System.out.println("Project updated: " + updated);

        boolean deleted = projectService.deleteProject(savedProject.getId());
        System.out.println("Project deleted: " + deleted);
    }
}
