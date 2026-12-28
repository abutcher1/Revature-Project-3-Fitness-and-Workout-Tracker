package com.revature.fitness.dto;
import java.time.LocalDate;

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
    LocalDate workoutDate
) {}
