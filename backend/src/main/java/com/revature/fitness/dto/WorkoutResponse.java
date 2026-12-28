package com.revature.fitness.dto;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.revature.fitness.model.Workout;

public record WorkoutResponse(
    Long id,
    String name,
    String description,
    Integer durationMinutes,
    LocalDate workoutDate,
    Integer sets,
    Integer reps,
    BigDecimal weightLbs
) {
    public static WorkoutResponse fromWorkout(Workout workout) {
        return new WorkoutResponse(
            workout.getId(),
            workout.getName(),
            workout.getDescription(),
            workout.getDurationMinutes(),
            workout.getWorkoutDate(),
            workout.getSets(),
            workout.getReps(),
            workout.getWeightLbs()
        );
    }
}
