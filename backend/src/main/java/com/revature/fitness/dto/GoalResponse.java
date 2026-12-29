package com.revature.fitness.dto;

import com.revature.fitness.model.Goal;
import com.revature.fitness.model.GoalStatus;
import java.time.LocalDate;

/**
 * Goal response DTO.
 * Represents the response format for a goal, including its ID, title, current and target values,
 * target date, status, and progress percentage.
 */
public record GoalResponse(
        Long id, String title, double current, double target,
        LocalDate targetDate, GoalStatus status, double progressPercentage
) {
    public static GoalResponse from(Goal goal) {
        return new GoalResponse(
                goal.getId(), goal.getTitle(), goal.getCurrent(), goal.getTarget(),
                goal.getTargetDate(), goal.getStatus(), goal.getProgressPercentage());
    }
}