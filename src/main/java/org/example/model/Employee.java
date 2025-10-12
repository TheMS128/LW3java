package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.sql.Time;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee implements Identifiable {
    private Long id;
    private String fullName;
    private Integer hourlyRate;
    private Time hireTime;
}