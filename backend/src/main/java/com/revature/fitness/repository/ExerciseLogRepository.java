package com.revature.fitness.repository;

import com.revature.fitness.model.ExerciseLog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseLogRepository extends JpaRepository<ExerciseLog, Long> {

    /** Everything the user has logged, newest first. */
    List<ExerciseLog> findAllByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    /** One workout's exercises in the order they were logged (the order they were performed). */
    List<ExerciseLog> findAllByWorkoutIdAndOwnerIdOrderByCreatedAtAsc(Long workoutId, Long ownerId);

    /** Ownership-checked lookup: empty if the exercise doesn't exist or belongs to someone else. */
    Optional<ExerciseLog> findByIdAndOwnerId(Long id, Long ownerId);
}
