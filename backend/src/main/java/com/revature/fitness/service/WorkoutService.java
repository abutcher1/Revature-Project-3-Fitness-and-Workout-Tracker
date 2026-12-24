package com.revature.fitness.service;
import com.revature.fitness.repository.WorkoutRepository;

public class WorkoutService {
    private final WorkoutRepository WorkoutRepository;

    public WorkoutService(WorkoutRepository workoutRepo) {
        this.WorkoutRepository = workoutRepo;
    }
}
