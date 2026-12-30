package com.revature.fitness.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Workout {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 255)
    private String description;

    @NotNull
    @Positive
    private Integer durationMinutes;

    @NotNull
    private LocalDate workoutDate;

    // I have left these nullable in case the workout is not a strength training session, cardio or similar
    @Positive
    private Integer sets;

    @Positive
    private Integer reps;

    @Positive
    @Column(precision = 6, scale = 2)
    @Digits(integer = 4, fraction = 2)
    private BigDecimal weightLbs;
}