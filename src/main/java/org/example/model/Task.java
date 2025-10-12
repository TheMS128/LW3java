package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task implements Identifiable {
    private Long id;
    private String description;
    private Integer estimatedHours;
    private Long projectId;
    private Long employeeId;
}