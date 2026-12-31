package com.revature.fitness.service;

import com.revature.fitness.dto.ExerciseLogRequest;
import com.revature.fitness.dto.ExerciseLogResponse;
import com.revature.fitness.exception.ResourceNotFoundException;
import com.revature.fitness.model.ExerciseLog;
import com.revature.fitness.model.Workout;
import com.revature.fitness.repository.ExerciseLogRepository;
import com.revature.fitness.repository.WorkoutRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExerciseLogService {

    private final ExerciseLogRepository exerciseLogRepository;
    private final WorkoutRepository workoutRepository;
    private final CurrentUserService currentUserService;

    public ExerciseLogService(ExerciseLogRepository exerciseLogRepository,
                              WorkoutRepository workoutRepository,
                              CurrentUserService currentUserService) {
        this.exerciseLogRepository = exerciseLogRepository;
        this.workoutRepository = workoutRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<ExerciseLogResponse> getAllForCurrentUser() {
        return exerciseLogRepository
                .findAllByOwnerIdOrderByCreatedAtDesc(currentUserService.getCurrentUserId())
                .stream()
                .map(ExerciseLogResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExerciseLogResponse> getByWorkout(Long workoutId) {
        // Makes an unknown workout a 404 instead of an empty list.
        findWorkout(workoutId);
        return exerciseLogRepository
                .findAllByWorkoutIdAndOwnerIdOrderByCreatedAtAsc(workoutId, currentUserService.getCurrentUserId())
                .stream()
                .map(ExerciseLogResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExerciseLogResponse getById(Long id) {
        return ExerciseLogResponse.from(findOwnedExercise(id));
    }

    @Transactional
    public ExerciseLogResponse create(Long workoutId, ExerciseLogRequest request) {
        Workout workout = findWorkout(workoutId);
        ExerciseLog exercise = new ExerciseLog();
        exercise.setWorkout(workout);
        exercise.setOwner(currentUserService.getCurrentUser());
        applyRequest(request, exercise);
        return ExerciseLogResponse.from(exerciseLogRepository.save(exercise));
    }

    @Transactional
    public ExerciseLogResponse update(Long id, ExerciseLogRequest request) {
        ExerciseLog exercise = findOwnedExercise(id);

        // Optional move to another workout; the id from the request is checked like any other.
        Long targetWorkoutId = request.workoutId();
        if (targetWorkoutId != null && !targetWorkoutId.equals(exercise.getWorkout().getId())) {
            exercise.setWorkout(findWorkout(targetWorkoutId));
        }

        applyRequest(request, exercise);
        return ExerciseLogResponse.from(exerciseLogRepository.save(exercise));
    }

    @Transactional
    public void delete(Long id) {
        exerciseLogRepository.delete(findOwnedExercise(id));
    }

    // Finds the current user's exercise or throws, which the global handler turns into a 404.
    // Someone else's exercise looks exactly like a missing one.
    private ExerciseLog findOwnedExercise(Long id) {
        return exerciseLogRepository.findByIdAndOwnerId(id, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("ExerciseLog", id));
    }

    private Workout findWorkout(Long workoutId) {
        // TODO: swap to findByIdAndOwnerId once Workout adds owner
        return workoutRepository.findById(workoutId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout", workoutId));
    }

    // Copies the editable fields. Workout and owner are set separately by create/update.
    private void applyRequest(ExerciseLogRequest request, ExerciseLog exercise) {
        exercise.setExerciseName(request.exerciseName().trim());
        exercise.setSets(request.sets());
        exercise.setReps(request.reps());
        exercise.setWeightLbs(request.weightLbs());
        exercise.setNotes(request.notes());
    }
}
