package org.example.service;

import org.example.dao.IBaseDao;
import org.example.model.Project;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Optional;

@Service
public class ProjectService {

    private final IBaseDao<Project> projectDao;

    @Autowired
    public ProjectService(IBaseDao<Project> projectDao) {
        this.projectDao = projectDao;
    }

    public Project saveProject(Project project) throws SQLException {
        return projectDao.save(project);
    }

    public Optional<Project> findProjectById(Long id) throws SQLException {
        return projectDao.findById(id);
    }

    public boolean updateProject(Project project) throws SQLException {
        return projectDao.update(project);
    }

    public boolean deleteProject(Long id) throws SQLException {
        return projectDao.delete(id);
    }
}
