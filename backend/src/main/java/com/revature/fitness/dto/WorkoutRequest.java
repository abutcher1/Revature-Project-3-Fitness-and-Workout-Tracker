package com.revature.fitness.dto;
import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record WorkoutRequest(
    
    @NotBlank(message = "Name cannot be blank")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    String name,

    @Size(max = 255, message = "Description cannot exceed 255 characters")
    String description,

    @NotNull(message = "Duration cannot be null")
    @Positive(message = "Duration must be positive")
    Integer durationMinutes,

    @NotNull(message = "Date cannot be null")
    LocalDate workoutDate,

    @Positive(message = "Sets must be positive")
    Integer sets,

    @Positive(message = "Reps must be positive")
    Integer reps,

    @Digits(integer = 4, fraction = 2, message = "Weight must have at most 4 integer digits and 2 fraction digits")
    @Positive(message = "Weight must be positive")
    BigDecimal weightLbs
) {}
