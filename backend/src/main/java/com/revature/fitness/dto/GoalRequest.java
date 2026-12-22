package com.revature.fitness.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * Goal request DTO.
 * Represents the request format for creating or updating a goal, including its title, current and target values,
 * and target date.
 * 
 * Title will be validated to ensure it is not blank and does not exceed 100 characters.
 * Target value will be validated to ensure it is not null and is positive.
 * Current value will be validated to ensure it is not null and is non-negative.
 */
public record GoalRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull @Positive Double target,
        @NotNull @PositiveOrZero Double current,
        LocalDate targetDate
) {}