package com.revature.fitness.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "goals")
public class Goal {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private double current;
    
    @Column(nullable = false)
    private double target;

    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GoalStatus status = GoalStatus.PENDING;

    public Goal() {}

    public Goal(String title, double target, LocalDate targetDate) {
        this.title = title;
        this.target = target;
        this.targetDate = targetDate;
    }

    /**
     * Calculates the progress percentage of the goal based on the current and target values
     * @return The progress percentage of the goal as a double value with 2 decimal places
     * @throws IllegalStateException If the target or current value is invalid (target <= 0 or current < 0))
     */
    public double getProgressPercentage() {
        if (target <= 0 || current < 0) {
            throw new IllegalStateException("Cannot calculate progress percentage because target or current value is not valid ");
        }
        double result = Math.min((current / target) * 100, 100.0);
        return Math.floor(result * 100.0) / 100.0;
    }

    /**
     * Refreshes the status of the goal based on the current and target values.
     * If the goal is abandoned or on hold, the status remains unchanged.
     * If the current value meets or exceeds the target, the status is set to COMPLETED.
     * If the current value is greater than 0 but less than the target, the status is set to IN_PROGRESS.
     * Otherwise, the status is set to PENDING.
     */
    public void refreshStatus() {
        if (status == GoalStatus.ABANDONED || status == GoalStatus.ON_HOLD) {
            return;
        }
        if (current >= target) {
            status = GoalStatus.COMPLETED;
        } else if (current > 0) {
            status = GoalStatus.IN_PROGRESS;
        } else {
            status = GoalStatus.PENDING;
        }
    }

    // Getters and setters for the fields above
    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getCurrent() { return current; }
    public void setCurrent(double current) { this.current = current; }

    public double getTarget() { return target; }
    public void setTarget(double target) { this.target = target; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public GoalStatus getStatus() { return status; }
    public void setStatus(GoalStatus status) { this.status = status; }
}