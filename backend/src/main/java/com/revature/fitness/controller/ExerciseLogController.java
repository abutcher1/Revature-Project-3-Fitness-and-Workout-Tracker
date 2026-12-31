package com.revature.fitness.controller;

import com.revature.fitness.dto.ExerciseLogRequest;
import com.revature.fitness.dto.ExerciseLogResponse;
import com.revature.fitness.service.ExerciseLogService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Paths live on each method because exercises are reachable both under a workout
// (list/create) and on their own (get/update/delete).
@RestController
@RequestMapping("/api")
public class ExerciseLogController {

    private final ExerciseLogService exerciseLogService;

    public ExerciseLogController(ExerciseLogService exerciseLogService) {
        this.exerciseLogService = exerciseLogService;
    }

    @GetMapping("/exercises")
    public List<ExerciseLogResponse> getAllExercises() {
        return exerciseLogService.getAllForCurrentUser();
    }

    @GetMapping("/workouts/{workoutId}/exercises")
    public List<ExerciseLogResponse> getExercisesByWorkout(@PathVariable Long workoutId) {
        return exerciseLogService.getByWorkout(workoutId);
    }

    @PostMapping("/workouts/{workoutId}/exercises")
    @ResponseStatus(HttpStatus.CREATED)
    public ExerciseLogResponse createExercise(@PathVariable Long workoutId,
                                              @Valid @RequestBody ExerciseLogRequest request) {
        return exerciseLogService.create(workoutId, request);
    }

    @GetMapping("/exercises/{id}")
    public ExerciseLogResponse getExerciseById(@PathVariable Long id) {
        return exerciseLogService.getById(id);
    }

    @PutMapping("/exercises/{id}")
    public ExerciseLogResponse updateExercise(@PathVariable Long id,
                                              @Valid @RequestBody ExerciseLogRequest request) {
        return exerciseLogService.update(id, request);
    }

    @DeleteMapping("/exercises/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExercise(@PathVariable Long id) {
        exerciseLogService.delete(id);
    }
}
