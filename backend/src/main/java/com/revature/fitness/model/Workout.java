package com.revature.fitness.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Data
public class Workout {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY);
    private Long id;

    private String name;
    private String description;
    private Integer duration;
    private Integer reps;
    private Integer sets;
    private Integer weight;
}
