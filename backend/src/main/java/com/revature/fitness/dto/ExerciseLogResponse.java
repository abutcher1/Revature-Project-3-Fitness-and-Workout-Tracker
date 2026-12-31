package com.revature.fitness.dto;

import com.revature.fitness.model.ExerciseLog;
import java.math.BigDecimal;

public record ExerciseLogResponse(
    Long id,
    Long workoutId,
    String workoutName,
    String exerciseName,
    Integer sets,
    Integer reps,
    BigDecimal weightLbs,
    String notes
) {
    // Reads the lazy workout, so call this inside a transaction (the service does).
    public static ExerciseLogResponse from(ExerciseLog exercise) {
        return new ExerciseLogResponse(
            exercise.getId(),
            exercise.getWorkout().getId(),
            exercise.getWorkout().getName(),
            exercise.getExerciseName(),
            exercise.getSets(),
            exercise.getReps(),
            exercise.getWeightLbs(),
            exercise.getNotes()
        );
    }
}
