package com.revature.fitness.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.revature.fitness.model.Workout;

@Repository
public interface WorkoutRepository extends JpaRepository<Workout, Long> {
}
