package com.revature.fitness.service;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.revature.fitness.dto.WorkoutRequest;
import com.revature.fitness.dto.WorkoutResponse;
import com.revature.fitness.exception.ResourceNotFoundException;
import com.revature.fitness.model.Workout;
import com.revature.fitness.repository.WorkoutRepository;

@Service
@Transactional
public class WorkoutService {
    private final WorkoutRepository workoutRepository;

    public WorkoutService(WorkoutRepository workoutRepo) {
        this.workoutRepository = workoutRepo;
    }

    public WorkoutResponse saveWorkout(WorkoutRequest request) {
        Workout workout = new Workout();
        applyRequest(request, workout);
        return WorkoutResponse.fromWorkout(workoutRepository.save(workout));
    }

    public WorkoutResponse updateWorkout(Long id, WorkoutRequest request) {
        Workout workout = findWorkout(id);
        applyRequest(request, workout);
        return WorkoutResponse.fromWorkout(workoutRepository.save(workout));
    }

    @Transactional(readOnly = true)
    public WorkoutResponse getWorkoutById(Long id) {
        return WorkoutResponse.fromWorkout(findWorkout(id));
    }

    public void deleteWorkout(Long id) {
        workoutRepository.delete(findWorkout(id));
    }

    @Transactional(readOnly = true)
    public List<WorkoutResponse> getAllWorkouts() {
        return workoutRepository.findAll()
                .stream()
                .map(WorkoutResponse::fromWorkout)
                .toList();
    }

    // Finds a workout or throws, which the global handler turns into a 404
    private Workout findWorkout(Long id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout", id));
    }

    // Copies the entity from the request object
    private void applyRequest(WorkoutRequest request, Workout workout) {
        workout.setName(request.name());
        workout.setDescription(request.description());
        workout.setDurationMinutes(request.durationMinutes());
        workout.setWorkoutDate(request.workoutDate());
        workout.setSets(request.sets());
        workout.setReps(request.reps());
        workout.setWeightLbs(request.weightLbs());
    }

    // TODO - implement user
    // public List<Workout> findByOwnerId(Long ownerId) {
    //     return (List<Workout>) workoutRepository.findByOwnerId(ownerId);
    // }

    // public Workout findByIdAndOwnerId(Long id, Long ownerId) {
    //     return workoutRepository.findByIdAndOwnerId(id, ownerId) orElseThrow(() -> new ResourceNotFoundException("Workout", id));
    // }

    // public List<Workout> findByOwnerIdAndWorkoutDate(Long ownerId, LocalDate date) {
    //     return (List<Workout>) workoutRepository.findByOwnerIdAndWorkoutDate(ownerId, date);
    // }
}
