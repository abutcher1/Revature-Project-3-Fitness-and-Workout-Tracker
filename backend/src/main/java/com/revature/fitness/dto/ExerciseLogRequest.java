package com.revature.fitness.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ExerciseLogRequest(

    @NotBlank(message = "Exercise name cannot be blank")
    @Size(max = 100, message = "Exercise name cannot exceed 100 characters")
    String exerciseName,

    @NotNull(message = "Sets cannot be null")
    @Min(value = 1, message = "Sets must be at least 1")
    Integer sets,

    @NotNull(message = "Reps cannot be null")
    @Min(value = 1, message = "Reps must be at least 1")
    Integer reps,

    // 0 is allowed so bodyweight exercises can be logged
    @NotNull(message = "Weight cannot be null")
    @DecimalMin(value = "0.00", message = "Weight cannot be negative")
    @Digits(integer = 4, fraction = 2, message = "Weight must have at most 4 integer digits and 2 fraction digits")
    BigDecimal weightLbs,

    @Size(max = 300, message = "Notes cannot exceed 300 characters")
    String notes,

    // Optional. Only used by PUT /api/exercises/{id} to move the exercise to another workout.
    // Ignored on POST, where the workout id comes from the URL path.
    Long workoutId
) {}
