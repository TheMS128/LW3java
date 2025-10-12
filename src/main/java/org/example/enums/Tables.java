package org.example.enums;

import lombok.Getter;

@Getter
public enum Tables {

    PROJECTS_TABLE("Projects", "project_id"),
    EMPLOYEES_TABLE("Employees", "employee_id"),
    TASKS_TABLE("Tasks", "project_id");

    private final String tableName;
    private final String idColumnName;

    Tables(String tableName, String idColumnName) {
        this.tableName = tableName;
        this.idColumnName = idColumnName;
    }
}