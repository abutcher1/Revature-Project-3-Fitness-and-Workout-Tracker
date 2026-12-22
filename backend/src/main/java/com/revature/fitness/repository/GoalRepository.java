package com.revature.fitness.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.revature.fitness.model.Goal;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing goals in the fitness application.
 * 
 * Will be able to:
 * - Find all goals for a specific user
 * - Find a specific goal for a specific user
 */
public interface GoalRepository extends JpaRepository<Goal, Integer> {
    // List<Goal> findByUserId(int userId);
    // Optional<Goal> findByUserIdAndId(int userId, int id);
}