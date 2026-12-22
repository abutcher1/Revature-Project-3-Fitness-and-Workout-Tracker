package com.revature.fitness.model;

/**
 * Represents the status of a goal in the fitness application.
 * 
 * Possible statuses include:
 * - IN_PROGRESS: The goal is currently being worked on.
 * - COMPLETED: The goal has been successfully achieved.
 * - ABANDONED: The goal has been abandoned.
 * - ON_HOLD: The goal is temporarily on hold.
 * - PENDING: The goal is yet to be started.
 */
public enum GoalStatus {
    IN_PROGRESS,
    COMPLETED,
    ABANDONED,
    ON_HOLD,
    PENDING
}