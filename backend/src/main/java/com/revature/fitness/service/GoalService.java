package com.revature.fitness.service;

import com.revature.fitness.dto.GoalRequest;
import com.revature.fitness.dto.GoalResponse;
import com.revature.fitness.exception.ResourceNotFoundException;
import com.revature.fitness.model.Goal;
import com.revature.fitness.repository.GoalRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GoalService {
    private final GoalRepository goalRepository;

    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    /**
     * Retrieves all goals.
     * @return A list of all goals as GoalResponse objects.
     */
    @Transactional(readOnly = true)
    public List<GoalResponse> findAll() {
        return goalRepository.findAll()
                .stream()
                .map(GoalResponse::from)
                .toList();
    }

    /**
     * Retrieves a goal by its ID.
     * @param id The ID of the goal to retrieve.
     * @return The goal with the specified ID as a GoalResponse.
     * @throws ResourceNotFoundException If no goal is found with the specified ID.
     */
    @Transactional(readOnly = true)
    public GoalResponse findById(Long id) {
        return GoalResponse.from(getGoal(id));
    }

    /**
     * Retrieves a goal by its ID.
     * @param id The ID of the goal to retrieve.
     * @return The goal with the specified ID.
     * @throws ResourceNotFoundException If no goal is found with the specified ID.
     */
    private Goal getGoal(Long id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found with id ", id));
    }

    /**
     * Applies the properties from the given GoalRequest to the specified Goal.
     * This includes setting the title, current value, target value, target date, and refreshing the status.
     * @param request The GoalRequest containing the new properties for the goal.
     * @param goal The Goal to which the properties will be applied.
     */
    private void apply(GoalRequest request, Goal goal) {
        goal.setTitle(request.title());
        goal.setCurrent(request.current());
        goal.setTarget(request.target());
        goal.setTargetDate(request.targetDate());
        goal.refreshStatus();
    }

    /**
     * Creates a new goal based on the provided GoalRequest.
     * @param request The GoalRequest containing the properties for the new goal.
     * @return The created goal as a GoalResponse.
     */
    public GoalResponse create(GoalRequest request) {
        Goal goal = new Goal();
        apply(request, goal);
        return GoalResponse.from(goalRepository.save(goal));
    }

    /**
     * Updates an existing goal based on the provided GoalRequest.
     * @param id The ID of the goal to update.
     * @param request The GoalRequest containing the new properties for the goal.
     * @return The updated goal as a GoalResponse.
     */
    public GoalResponse update(Long id, GoalRequest request) {
        Goal goal = getGoal(id);
        apply(request, goal);
        return GoalResponse.from(goalRepository.save(goal));
    }

    /**
     * Deletes a goal by its ID.
     * @param id The ID of the goal to delete.
     * @throws ResourceNotFoundException If no goal is found with the specified ID.
     */
    public void delete(Long id) {
        goalRepository.delete(getGoal(id));
    }
}