package com.revature.fitness.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * One exercise performed as part of a workout (e.g. "Bench Press, 4 x 8 @ 135 lb").
 * Table: {@code exercise_log}. Belongs to one Workout and is owned by one User.
 */
@Entity
@Getter
@Setter
public class ExerciseLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unidirectional: Workout knows nothing about its exercises. The database itself deletes
    // the child rows when a workout is deleted (ON DELETE CASCADE).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Workout workout;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String exerciseName;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer sets;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer reps;

    // 0.00 is allowed so bodyweight exercises (push-ups, pull-ups) can be logged.
    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 4, fraction = 2)
    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal weightLbs;

    @Size(max = 300)
    @Column(length = 300)
    private String notes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
