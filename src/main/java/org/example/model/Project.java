package org.example.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project implements Identifiable {
    private Long id;
    private String name;
    private Double budget;
    private LocalDate startDate;

    public Project(String name, Double budget, LocalDate startDate) {
        this.name = name;
        this.budget = budget;
        this.startDate = startDate;
    }
}