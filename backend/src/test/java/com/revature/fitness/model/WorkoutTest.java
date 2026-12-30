package com.revature.fitness.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class WorkoutTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private Workout workout;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    @BeforeEach
    void createValidWorkout() {
        workout = new Workout();
        workout.setName("Bench Press");
        workout.setDescription("Upper body");
        workout.setDurationMinutes(45);
        workout.setWorkoutDate(LocalDate.of(2026, 1, 15));
        workout.setSets(3);
        workout.setReps(10);
        workout.setWeightLbs(new BigDecimal("135.50"));
    }

    @Test
    void validWorkoutHasNoViolations() {
        assertThat(invalidFields()).isEmpty();
    }

    @Test
    void optionalFieldsMayBeNull() {
        workout.setDescription(null);
        workout.setSets(null);
        workout.setReps(null);
        workout.setWeightLbs(null);

        assertThat(invalidFields()).isEmpty();
    }

    @Test
    void requiredFieldsMustNotBeNull() {
        workout.setName(null);
        workout.setDurationMinutes(null);
        workout.setWorkoutDate(null);

        assertThat(invalidFields()).containsExactlyInAnyOrder("name", "durationMinutes", "workoutDate");
    }

    @Test
    void textAtMaximumLengthIsValid() {
        workout.setName("a".repeat(100));
        workout.setDescription("a".repeat(255));

        assertThat(invalidFields()).isEmpty();
    }

    @Test
    void textOverMaximumLengthIsInvalid() {
        workout.setName("a".repeat(101));
        workout.setDescription("a".repeat(256));

        assertThat(invalidFields()).containsExactlyInAnyOrder("name", "description");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void setsRepsAndWeightMustBePositive(int value) {
        workout.setSets(value);
        workout.setReps(value);
        workout.setWeightLbs(BigDecimal.valueOf(value));

        assertThat(invalidFields()).containsExactlyInAnyOrder("sets", "reps", "weightLbs");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "9999.99"})
    void weightWithinDigitLimitsIsValid(String weight) {
        workout.setWeightLbs(new BigDecimal(weight));

        assertThat(invalidFields()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"10000", "100.125"})
    void weightOutsideDigitLimitsIsInvalid(String weight) {
        workout.setWeightLbs(new BigDecimal(weight));

        assertThat(invalidFields()).containsExactly("weightLbs");
    }

    private List<String> invalidFields() {
        return validator.validate(workout).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .toList();
    }
}
