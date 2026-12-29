package com.revature.fitness.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.revature.fitness.model.Workout;

@Repository
public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    //find workouts by owner
    //List<Workout> findByOwnerId(Long ownerId);

    //find workout by specific ID and user
    //Optional<Workout> findByIdAndOwnerId(Long id, Long ownerId);

    //find workouts by owner and date
    //List<Workout> findByOwnerIdAndWorkoutDate(Long ownerId, LocalDate date);

    //TODO - implement user object
}